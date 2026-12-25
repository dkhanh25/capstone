import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it } from 'vitest'
import { GoalForm } from '@/components/forms/fields.stories'
import { TabularData } from './shared.stories'

it('renders the TanStack table header and value', () => {
  render(<TabularData />)
  expect(screen.getByRole('columnheader')).toHaveTextContent('Tên mục tiêu')
  expect(screen.getByRole('cell')).toHaveTextContent('Đánh giá mã nguồn')
})
it('keeps the selected duration when a required field fails', async () => {
  const user = userEvent.setup()
  render(<GoalForm />)
  await user.selectOptions(screen.getByLabelText('Số phút'), '30')
  await user.click(screen.getByRole('button', { name: 'Kiểm tra' }))
  expect(await screen.findByRole('alert')).toHaveTextContent('Nhập tên mục tiêu')
  expect(screen.getByLabelText('Số phút')).toHaveValue('30')
  expect(screen.getByRole('textbox')).toHaveFocus()
})
