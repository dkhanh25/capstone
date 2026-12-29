import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it } from 'vitest'
import { renderWithProviders } from '@/test/render'
import { setup } from '../../../../contracts/uc08a-reminders/fixture.json'
import { db } from '../../../mocks/node'
import { ReminderBell } from './reminder-bell'

it('opens the matching plan and returns focus to the bell on Escape', async () => {
  const user = userEvent.setup()
  const goalId = setup.goalId
  db.reminders.set(goalId, {
    ...setup.reminder,
    state: 'enabled' as const,
    dueAt: new Date().toISOString(),
  })
  renderWithProviders(<ReminderBell goalId={goalId} />)
  const bell = await screen.findByRole('button', { name: 'Thông báo, có lịch rà soát' })
  await user.click(bell)
  expect(await screen.findByRole('link', { name: /Mở kế hoạch/ })).toHaveAttribute(
    'href',
    `/plan?goalId=${goalId}`,
  )
  expect(screen.getByRole('link', { name: 'Chỉnh lịch' })).toHaveAttribute(
    'href',
    `/schedule?goalId=${goalId}`,
  )
  await user.keyboard('{Escape}')
  expect(screen.queryByRole('dialog')).toBeNull()
  expect(bell).toHaveFocus()
})
it('shows the schedule shortcut when there are no checkpoints', async () => {
  renderWithProviders(<ReminderBell />)
  await userEvent.click(screen.getByRole('button', { name: 'Thông báo' }))
  expect(await screen.findByText(/Chưa có lịch/)).toBeVisible()
  expect(screen.getByRole('link', { name: 'Chỉnh lịch' })).toHaveAttribute('href', '/schedule')
})
