import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it } from 'vitest'
import { renderWithProviders } from '@/test/render'
import { db } from '../../../mocks/node'
import { SuggestionFeedback } from './suggestion-feedback'

it('FR10 retries, revises and withdraws independently of a plan', async () => {
  const user = userEvent.setup()
  renderWithProviders(<SuggestionFeedback id="s1" version="sv1" />)
  const reason = screen.getByLabelText(/Lý do/)
  await user.type(reason, 'Cần ví dụ')
  db.settings.failure = '500'
  const submit = screen.getByRole('button', { name: 'Không hữu ích' })
  await user.click(submit)
  expect(await screen.findByRole('alert')).toBeVisible()
  expect(reason).toHaveValue('Cần ví dụ')
  await user.click(submit)
  await screen.findByText('Đã ghi nhận không hữu ích.')
  await user.click(screen.getByRole('button', { name: 'Hữu ích' }))
  await screen.findByText('Đã ghi nhận hữu ích.')
  await user.click(screen.getByRole('button', { name: 'Rút phản hồi' }))
  await screen.findByText('Đã rút phản hồi.')
  expect(reason).toHaveValue('')
  expect(db.feedback.get('s1')?.reason).toBeNull()
  expect(db.plans.size).toBe(0)
})
