import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it } from 'vitest'
import { renderWithProviders } from '@/test/render'
import { createDemoDb } from '../../../mocks/db/demo'
import { db } from '../../../mocks/node'
import { AssessmentPage } from './assessment-page'

it('keeps feedback in a dialog, restores focus and retains the draft on reopen', async () => {
  const user = userEvent.setup()
  const demo = createDemoDb()
  for (const [id, run] of demo.runs) db.runs.set(id, run)
  renderWithProviders(<AssessmentPage goalId="g1" />)
  const trigger = await screen.findByRole('button', { name: 'Xem chi tiết và phản biện' })
  const summary = 'Bạn không đồng ý với kết quả?'
  expect(screen.queryByText(summary)).toBeNull()
  const open = async () => {
    await user.click(trigger)
    const dialog = within(await screen.findByRole('dialog', { name: 'Chi tiết và phản biện' }))
    await user.click(dialog.getByText(summary))
    return dialog.getByLabelText('Lý do chưa đồng ý')
  }
  await user.type(await open(), 'Cần xem lại')
  await user.keyboard('{Escape}')
  await waitFor(() => expect(trigger).toHaveFocus())
  expect(screen.queryByRole('dialog')).toBeNull()
  expect(await open()).toHaveValue('Cần xem lại')
  await user.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Đóng' }))
  expect(screen.queryByRole('dialog')).toBeNull()
})
