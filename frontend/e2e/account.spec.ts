import AxeBuilder from '@axe-core/playwright'
import { expect, test } from '@playwright/test'

const mock = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${mock}/reset`, { headers })).ok()).toBe(true)
})

for (const width of [320, 390, 1280]) {
  test.describe(`account at ${width}`, () => {
    const mobile = width < 768
    test.use({
      viewport: { width, height: width === 320 ? 568 : 844 },
      hasTouch: mobile,
      isMobile: mobile,
    })
    test('avatar opens the profile, saves the name and returns focus', async ({ page }) => {
      await page.goto('/plan')
      const trigger = page.getByRole('button', { name: /^Tài khoản/ })
      const avatar = trigger.locator('.avatar')
      const panel = page.getByRole('dialog', { name: 'Tài khoản' })
      await expect(trigger).toHaveAccessibleName('Tài khoản, Minh Anh')
      if (mobile) await avatar.tap()
      else await avatar.click()
      await expect(panel).toBeVisible()
      expect(await panel.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
      const bounds = await panel.boundingBox()
      expect(bounds?.width).toBe(mobile ? width : 384)
      if (width === 390)
        expect(
          (await new AxeBuilder({ page }).include('[role="dialog"]').analyze()).violations.map(
            (v) => v.id,
          ),
        ).toEqual([])
      const input = panel.getByLabel('Tên hiển thị')
      const save = panel.getByRole('button', { name: 'Lưu thay đổi' })
      await expect(save).toBeDisabled()
      await input.fill('   ')
      await save.click()
      await expect(input).toHaveAccessibleDescription('Nhập tên hiển thị.')
      await expect(input).toBeFocused()
      await input.fill('  Khánh Trần  ')
      const patch = page.waitForRequest(
        (r) => r.url().endsWith('/api/v1/accounts/current') && r.method() === 'PATCH',
      )
      await save.click()
      expect((await patch).postDataJSON()).toEqual({ displayName: 'Khánh Trần' })
      await expect(panel.getByRole('status')).toHaveText('Đã lưu hồ sơ.')
      await expect(save).toBeDisabled()
      await panel.getByRole('button', { name: 'Đóng tài khoản' }).click()
      await expect(trigger).toBeFocused()
      await expect(avatar).toHaveAttribute('data-initial', 'K')
      expect(await avatar.evaluate((el) => getComputedStyle(el, '::before').content)).toBe('"K"')
      await page.reload()
      await expect(trigger).toHaveAccessibleName('Tài khoản, Khánh Trần')
      await trigger.focus()
      await page.keyboard.press('Enter')
      await expect(panel).toBeVisible()
      await input.fill('Bản nháp')
      await page.keyboard.press('Escape')
      await expect(trigger).toBeFocused()
      await trigger.click()
      await expect(input).toHaveValue('Khánh Trần')
      await expect(page).toHaveURL('/plan')
    })
  })
}
test('failed profile update preserves the draft and never changes another account', async ({
  page,
  request,
}) => {
  const config = (data: object) => request.post(`${mock}/config`, { headers, data })
  await page.goto('/plan')
  const trigger = page.getByRole('button', { name: /^Tài khoản/ })
  await trigger.click()
  const input = page.getByLabel('Tên hiển thị')
  const save = page.getByRole('button', { name: 'Lưu thay đổi' })
  await input.fill('Tên đang sửa')
  await config({ failure: '503' })
  await save.click()
  await expect(page.getByRole('alert')).toContainText('Chưa lưu được')
  await expect(input).toHaveValue('Tên đang sửa')
  await save.click()
  await expect(page.getByRole('status')).toHaveText('Đã lưu hồ sơ.')
  await config({ session: 'other' })
  await page.reload()
  await expect(trigger).toHaveAccessibleName('Tài khoản, An')
  expect(await (await request.get(`${mock}/state`)).text()).not.toContain('Tên đang sửa')
})
