import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { renderWithProviders } from '@/test/render'
import { db } from '../../../mocks/node'
import { GoalsPage } from './index'

describe('Goals', () => {
  it('loads and selects a goal and requests a filter change', async () => {
    const user = userEvent.setup()
    const change = vi.fn()
    renderWithProviders(<GoalsPage search={{}} change={change} />)
    expect(screen.getByRole('status')).toBeVisible()
    await user.click(await screen.findByRole('button', { name: /Thiết kế REST/ }))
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
