import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it, vi } from 'vitest'
import { listGoalActions } from '@/api/generated/uc05-actions'
import { renderWithProviders } from '@/test/render'
import { Editor } from './action-card'

it.each([
  ['Lưu kết quả', 'in_progress'],
  ['Hoàn thành', 'completed'],
])('records the same practice form through %s', async (label, state) => {
  const user = userEvent.setup()
  const read = async () => (await listGoalActions('g1')).items.find((a) => a.id === 'a3')
  const action = await read()
  if (!action) throw Error('Missing step')
  const close = vi.fn()
  renderWithProviders(
    <Editor
      practice
      action={action}
      goalId="g1"
      mode="result"
      refresh={async () => {}}
      close={close}
    />,
  )
  const button = screen.getByRole('button', { name: label })
  await user.click(button)
  expect(await screen.findByRole('alert')).toHaveTextContent('Nhập ghi chú hoặc chọn minh chứng')
  await user.type(screen.getByLabelText('Kết quả của bạn'), 'Cần kiểm tra biên trên.')
  await user.click(button)
  await waitFor(() => expect(close).toHaveBeenCalledTimes(1))
  expect(await read()).toMatchObject({ state, latestResult: { note: 'Cần kiểm tra biên trên.' } })
})
