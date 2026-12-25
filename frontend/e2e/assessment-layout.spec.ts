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
    await page.getByRole('checkbox', { name: /Chung/ }).press('Space')
    await page.getByRole('button', { name: 'Bắt đầu đánh giá' }).press('Enter')
    await page.getByText('R1 · Có căn cứ').press('Enter')
    await expect(page.getByText(/er8 .*Trực tiếp/)).toBeVisible()
    await page.getByRole('button', { name: 'Chọn ưu tiên R3' }).press('Enter')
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
