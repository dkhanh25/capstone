import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it, vi } from 'vitest'
import { renderWithProviders } from '@/test/render'
import { db } from '../../../mocks/node'
import { holdGoalWrite } from './goal-test-setup'
import { GoalsPage } from './index'
import type { Search } from './schemas'

function Page({ change }: { change?: (next: Search) => void }) {
  const [search, setSearch] = useState<Search>({})
  return (
    <GoalsPage
      search={search}
      change={(next) => {
        change?.(next)
        setSearch(next)
      }}
    />
  )
}

describe('Goals', () => {
  it('loads and selects a goal and requests a filter change', async () => {
    const user = userEvent.setup()
    const change = vi.fn()
    renderWithProviders(<Page change={change} />)
    expect(screen.getByRole('status')).toBeVisible()
    await user.click(await screen.findByRole('button', { name: /Thiết kế REST/ }))
    expect(change).toHaveBeenCalledWith({ goalId: 'g2' })
    expect(screen.getByRole('heading', { name: 'Thiết kế REST API' })).toBeVisible()
    await user.selectOptions(screen.getByRole('combobox'), 'paused')
    expect(change).toHaveBeenCalledWith({ state: 'paused' })
  })
  it('renders empty results', async () => {
    db.goals = []
    renderWithProviders(<GoalsPage search={{}} change={vi.fn()} />)
    expect(await screen.findByText(/Chưa có mục tiêu/)).toBeVisible()
  })
  it('can retry after failure', async () => {
    db.settings.failure = '500'
    renderWithProviders(<GoalsPage search={{}} change={vi.fn()} />)
    await userEvent.click(await screen.findByText('Thử lại'))
    expect(await screen.findByRole('heading', { name: 'Kiểm thử phần mềm' })).toBeVisible()
  })
})

describe('Goal transitions', () => {
  const button = (name: string) => screen.findByRole('button', { name })
  it('keeps pinned criteria and revision through the full lifecycle', async () => {
    const user = userEvent.setup()
    renderWithProviders(<GoalsPage search={{}} change={vi.fn()} />)
    await user.click(await screen.findByLabelText('Thông tin và thao tác khác'))
    const original = structuredClone(db.goals[0]?.goal)
    for (const name of ['Tạm dừng', 'Tiếp tục', 'Đóng mục tiêu', 'Mở lại']) {
      await user.click(await button(name))
    }
    expect(await button('Tạm dừng')).toBeEnabled()
    expect(db.goals[0]?.goal).toMatchObject({
      state: 'active',
      revisionId: original?.revisionId,
      revisionNo: original?.revisionNo,
      criteria: original?.criteria,
    })
    expect(screen.getByText(/phiên bản 0.1/)).toBeVisible()
  })
  it('refreshes an outdated tag without replaying the write', async () => {
    const user = userEvent.setup()
    renderWithProviders(<GoalsPage search={{}} change={vi.fn()} />)
    const pause = await button('Tạm dừng')
    const first = db.goals[0]
    if (!first) throw Error('Expected a seeded goal')
    first.version++
    await user.click(pause)
    expect(await screen.findByRole('alert')).toHaveTextContent('Mục tiêu đã thay đổi')
    expect(first.goal.state).toBe('active')
    await user.click(await button('Tạm dừng'))
    expect(await button('Tiếp tục')).toBeVisible()
    expect(screen.queryByRole('alert')).toBeNull()
  })
  it('blocks repeated submits and recovers after a failed transition', async () => {
    const user = userEvent.setup()
    renderWithProviders(<GoalsPage search={{}} change={vi.fn()} />)
    const pause = await button('Tạm dừng')
    await user.click(await screen.findByLabelText('Thông tin và thao tác khác'))
    const release = holdGoalWrite('*/api/v1/goals/:id/transitions')
    db.settings.failure = '500'
    await user.click(pause)
    try {
      expect(pause).toBeDisabled()
      expect(await button('Đóng mục tiêu')).toBeDisabled()
    } finally {
      release()
    }
    expect(await screen.findByRole('alert')).toHaveTextContent('Chưa xác nhận')
    await user.click(pause)
    expect(await button('Tiếp tục')).toBeVisible()
  })
  it('isolates manual goals from the previous selection', async () => {
    renderWithProviders(<Page />)
    await screen.findByText(/phiên bản 0.1/)
    await userEvent.click(screen.getByRole('button', { name: /Thiết kế REST/ }))
    await userEvent.click(await screen.findByLabelText('Thông tin và thao tác khác'))
    expect(await screen.findByText(/làm việc thủ công/)).toBeVisible()
    expect(screen.queryByText(/phiên bản 0.1/)).toBeNull()
  })
})
