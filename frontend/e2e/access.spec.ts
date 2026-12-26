import AxeBuilder from '@axe-core/playwright'
import { expect, test } from '@playwright/test'
import fixture from '../../contracts/uc00-accounts/fixture.json' with { type: 'json' }

const { scenarios } = fixture
const mock = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
const { email, password } = scenarios.login.request.body
test.use({ storageState: { cookies: [], origins: [] } })
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${mock}/reset`, { headers })).ok()).toBe(true)
  await request.post(`${mock}/config`, { headers, data: { session: 'expired' } })
})
test('cached sign-in renders without hydration errors after a protected redirect', async ({
  page,
}) => {
  const errors: string[] = []
  page.on('pageerror', (error) => errors.push(error.message))
  await page.goto('/login?mode=register')
  await expect(page.getByLabel('Tên hiển thị')).toBeVisible()
  await page.goto('/plan')
  await expect(page.getByRole('button', { name: 'Đăng nhập', exact: true })).toBeVisible()
  expect(new URL(page.url()).searchParams.get('next')).toBe('/plan')
  await page.reload()
  await expect(page.getByLabel('Mật khẩu', { exact: true })).toBeVisible()
  expect(errors).toEqual([])
})
for (const [path, width] of [
  ['/plan', 320],
  ['/criteria?tab=shared', 390],
  ['/goals', 1280],
] as const) {
  test(`fresh access at ${width} returns to ${path} and logs out`, async ({ page }) => {
    await page.setViewportSize({ width, height: 740 })
    await page.goto(path)
    const submit = page.getByRole('button', { name: 'Đăng nhập', exact: true })
    await expect(submit).toBeVisible()
    await expect(page.getByRole('alert')).toHaveCount(0)
    expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
      width,
    )
    if (width === 390)
      expect((await new AxeBuilder({ page }).analyze()).violations.map((v) => v.id)).toEqual([])
    await page.getByLabel('Email', { exact: true }).fill(email)
    const input = page.getByLabel('Mật khẩu', { exact: true })
    await input.fill('incorrect')
    await input.press('Enter')
    await expect(page.getByRole('alert')).toContainText('chưa đúng')
    await input.fill(password)
    await submit.click()
    await expect(page).toHaveURL(path)
    const account = page.getByRole('button', { name: /^Tài khoản/ })
    await expect(account).toBeVisible()
    await page.reload()
    await account.click()
    await page.getByRole('button', { name: 'Đăng xuất' }).click()
    await expect(submit).toBeVisible()
    await page.reload()
    await expect(submit).toBeVisible()
  })
}
test('registration, resend and verification require explicit confirmation', async ({ page }) => {
  await page.goto('/login')
  const button = (name: string) => page.getByRole('button', { name, exact: true })
  await button('Đăng ký').click()
  await page.getByLabel('Tên hiển thị').fill('Learner')
  await page.getByLabel('Email', { exact: true }).fill(email)
  await page.getByLabel('Mật khẩu', { exact: true }).fill(password)
  await button('Đăng ký').click()
  await expect(page.getByLabel('Nhập lại mật khẩu')).toBeFocused()
  await page.getByLabel('Nhập lại mật khẩu').fill(password)
  const posted = page.waitForRequest('**/api/v1/accounts')
  await button('Đăng ký').click()
  expect((await posted).postDataJSON()).toEqual(scenarios.register.request.body)
  await button('Yêu cầu gửi lại').click()
  await button('Gửi lại email').click()
  await expect(page.getByText('Kiểm tra hộp thư')).toBeVisible()
  await page.goto('/verify-email#id=ev1&token=fixture-verify')
  await expect(page).toHaveURL('/verify-email')
  await page.getByLabel('Mật khẩu', { exact: true }).fill(password)
  await button('Xác minh email').click()
  await expect(page.getByRole('status')).toContainText('đã được xác minh')
  await expect(button('Đăng nhập')).toBeVisible()
})
test('recovery, consumed link and reset', async ({ page }) => {
  await page.goto('/login')
  const button = (name: string) => page.getByRole('button', { name, exact: true })
  await button('Quên mật khẩu?').click()
  await page.getByLabel('Email', { exact: true }).fill(email)
  await button('Gửi liên kết').click()
  await expect(page.getByText('Kiểm tra hộp thư')).toBeVisible()
  for (const attempt of [1, 2]) {
    await page.goto('/reset-password#id=rec1&token=fixture-reset')
    await expect(page).toHaveURL('/reset-password')
    for (const label of ['Mật khẩu mới', 'Nhập lại mật khẩu mới'])
      await page.getByLabel(label, { exact: true }).fill(scenarios.reset.request.body.newPassword)
    await button('Lưu mật khẩu mới').click()
    if (attempt === 1) await expect(button('Đăng nhập')).toBeVisible()
    else await expect(page.getByRole('alert')).toContainText('hết hạn')
  }
})
test('expired session reauthenticates, then logout closes the other tab', async ({
  page,
  context,
}) => {
  await page.addInitScript(() => {
    if (!sessionStorage.getItem('seeded')) {
      localStorage.setItem('eterate.access', 'expired')
      sessionStorage.setItem('seeded', 'yes')
    }
  })
  await page.goto('/plan')
  await expect(page).toHaveURL(/\/login\?/)
  await expect(page.getByRole('alert')).toContainText('đã hết hạn')
  await page.getByLabel('Email', { exact: true }).fill(email)
  await page.getByLabel('Mật khẩu', { exact: true }).fill(password)
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click()
  await expect(page).toHaveURL('/plan')
  const other = await context.newPage()
  await other.goto('/goals')
  await expect(other.getByRole('button', { name: /^Tài khoản/ })).toBeVisible()
  await page.getByRole('button', { name: /^Tài khoản/ }).click()
  await page.getByRole('button', { name: 'Đăng xuất' }).click()
  await expect(other.getByRole('button', { name: 'Đăng nhập', exact: true })).toBeVisible()
})
