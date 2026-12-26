import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it } from 'vitest'
import { sessionKey } from '@/api'
import { getCurrentSession, updateCurrentAccount } from '@/api/generated/uc00-accounts'
import { renderWithProviders } from '@/test/render'
import { db } from '../../../mocks/node'
import { AccountPanel } from './account-panel'

it('opening the profile cannot end a session and a failed logout allows retry', async () => {
  const user = userEvent.setup()
  localStorage.setItem(sessionKey, 'fixture-access')
  renderWithProviders(<AccountPanel session={await getCurrentSession()} />)
  await user.click(screen.getByRole('button', { name: /^Tài khoản/ }))
  expect(db.settings.session).toBe('owner')
  const signOut = screen.getByRole('button', { name: 'Đăng xuất' })
  db.settings.failure = '503'
  await user.click(signOut)
  expect(await screen.findByRole('alert')).toHaveTextContent('Chưa thể đăng xuất')
  expect(localStorage.getItem(sessionKey)).toBe('fixture-access')
  await user.click(signOut)
  expect(db.settings.session).toBe('expired')
  expect(localStorage.getItem(sessionKey)).toBeNull()
})
it('rejects blank or unauthenticated profile changes without changing the owner', async () => {
  await expect(updateCurrentAccount({ displayName: '  ' })).rejects.toMatchObject({
    response: { status: 422, data: { errors: [{ pointer: '/displayName' }] } },
  })
  db.settings.session = 'expired'
  await expect(updateCurrentAccount({ displayName: 'Edited' })).rejects.toMatchObject({
    response: { status: 401 },
  })
  expect(db.displayNames.owner).toBe('Minh Anh')
})
