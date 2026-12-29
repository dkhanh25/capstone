import { expect, test } from '@playwright/test'

test.use({ baseURL: 'http://127.0.0.1:4180' })
for (const width of [320, 390, 1280]) {
  test(`assessment and planning keyboard flow at ${width}`, async ({ page, request }) => {
    const reset = await request.post('http://127.0.0.1:4100/__mock/reset', {
      headers: { 'X-Mock-Control': '1' },
    })
    expect(reset.ok()).toBeTruthy()
    await page.setViewportSize({ width, height: 800 })
    await page.goto('/evidence?goalId=g1')
    await page.getByLabel('Chọn bản này để đối chiếu').press('Space')
    await expect(page.getByRole('checkbox', { name: /Chung · Bản/ })).toBeChecked()
    await page.getByRole('button', { name: 'Bắt đầu đánh giá' }).press('Enter')
    await page.getByRole('link', { name: 'Xem nhận định', exact: true }).press('Enter')
    await page.getByRole('button', { name: 'Xem chi tiết và phản biện' }).press('Enter')
    await page.locator('summary', { hasText: '(R1)' }).press('Enter')
    await expect(page.getByText(/Trích từ Kiểm thử biên dưới/).first()).toBeVisible()
    await page.getByRole('button', { name: /^R3/ }).press('Enter')
    await page
      .getByRole('region', { name: 'Nhận định theo tiêu chí' })
      .getByRole('button', { name: 'Chọn làm ưu tiên' })
      .press('Enter')
    await page
      .getByRole('dialog')
      .getByRole('button', { name: 'Chọn làm ưu tiên: R3' })
      .press('Enter')
    const reason = page.getByLabel('Lý do ưu tiên')
    await reason.focus()
    await page.keyboard.press('Tab')
    await expect(page.getByRole('button', { name: 'Lưu ưu tiên' })).toBeFocused()
    await page.keyboard.press('Enter')
    await expect(page.getByLabel('Việc cần làm')).toBeVisible()
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
    await page.getByRole('button', { name: 'Bỏ bản nháp' }).press('Enter')
    await expect(page.getByRole('button', { name: 'Soạn từ ưu tiên' })).toBeVisible()
  })
}
