import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it } from 'vitest'
import { sessionKey } from '@/api'
import { db } from '../../../mocks/node'
import { AccessPage } from './access-page'
import { destination } from './destination'
import { validate } from './model'

it('keeps the permitted destination without secrets or arbitrary redirects', () => {
  expect(destination('/plan?goalId=g1&token=secret#anything')).toBe('/plan?goalId=g1')
  for (const next of [
    '//example.com',
    'https://example.com',
    '/login',
    '/reset-password',
    '/goals/../login',
    '/\\example.com',
  ])
    expect(destination(next)).toBe('/goals')
})
it('allows spaces and counts unicode code points for new passwords only', () => {
  const values = {
    displayName: 'An',
    email: 'a@example.org',
    password: '😀'.repeat(14),
    confirmation: '',
  }
  expect(validate('register', values).password).toBeDefined()
  expect(validate('login', values)).toEqual({})
  const phrase = `${values.password} `
  expect(validate('register', { ...values, password: phrase, confirmation: phrase })).toEqual({})
})
it('keeps an existing session on failed public login and retains email for retry', async () => {
  localStorage.setItem(sessionKey, 'previous')
  const user = userEvent.setup()
  render(<AccessPage initial="login" />)
  const email = screen.getByLabelText('Email')
  await user.type(email, 'a@example.org')
  await user.type(screen.getByLabelText('Mật khẩu'), 'bad')
  const submit = screen.getByRole('button', { name: 'Đăng nhập' })
  await user.click(submit)
  expect(await screen.findByRole('alert')).toHaveTextContent('chưa đúng')
  expect(localStorage.getItem(sessionKey)).toBe('previous')
  expect(email).toHaveValue('a@example.org')
  db.settings.failure = '429'
  await user.click(submit)
  expect(await screen.findByRole('alert')).toHaveTextContent('quá nhiều')
  expect(submit).toBeDisabled()
})
it('offers a new link when email parameters are missing', () => {
  render(<AccessPage initial="reset" />)
  expect(screen.getByRole('alert')).toHaveTextContent('hết hạn')
  expect(screen.queryByLabelText('Mật khẩu mới')).toBeNull()
  expect(screen.getByRole('button', { name: 'Yêu cầu liên kết mới' })).toBeEnabled()
})
