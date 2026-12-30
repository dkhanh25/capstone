import { expect, test } from '@playwright/test'
import { selectEvidence } from './select-evidence'

test.use({ baseURL: 'http://127.0.0.1:4180' })
for (const width of [320, 390, 1280]) {
  test(`assessment and planning keyboard flow at ${width}`, async ({ page, request }) => {
    const reset = await request.post('http://127.0.0.1:4100/__mock/reset', {
      headers: { 'X-Mock-Control': '1' },
    })
    expect(reset.ok()).toBeTruthy()
    await page.setViewportSize({ width, height: 800 })
    await page.goto('/evidence?goalId=g1')
    await selectEvidence(page)
    await page.getByLabel('Đánh giá trực tiếp').check()
    await page.getByRole('button', { name: 'Xem phạm vi' }).click()
    await page.getByRole('button', { name: 'Xác nhận gửi AI để đánh giá' }).press('Enter')
    await expect(page.getByRole('heading', { name: 'Nhận định', exact: true })).toBeVisible({
      timeout: 10000,
    })
    await page.getByRole('button', { name: 'Xem chi tiết và phản biện' }).press('Enter')
    const dialog = page.getByRole('dialog', { name: 'Chi tiết và phản biện' })
    await expect(dialog).toBeVisible()
    await dialog.locator('summary', { hasText: '(R1)' }).press('Enter')
    await expect(page.getByText(/Trích từ Kiểm thử biên dưới/).first()).toBeVisible()
    await page.keyboard.press('Escape')
    await expect(dialog).toBeHidden()
    await expect(page.getByRole('button', { name: 'Xem chi tiết và phản biện' })).toBeFocused()
    await page.getByRole('button', { name: /^R3/ }).press('Enter')
    await page
      .getByRole('region', { name: 'Nhận định theo tiêu chí' })
      .getByRole('button', { name: 'Chọn làm ưu tiên' })
      .press('Enter')
    const priority = page.getByRole('dialog', { name: 'Chọn làm ưu tiên' })
    await expect(priority).toBeVisible()
    const layout = () =>
      priority.evaluate((element) => ({
        width: element.getBoundingClientRect().width,
        content: element.clientWidth,
        gutter: getComputedStyle(element).scrollbarGutter,
        overflows: element.scrollHeight > element.clientHeight,
      }))
    const before = await layout()
    expect(before.gutter).toContain('stable')
    await page.setViewportSize({ width, height: 400 })
    const short = await layout()
    expect(short.overflows).toBe(true)
    expect(short.width).toBe(before.width)
    expect(short.content).toBe(before.content)
    await page.setViewportSize({ width, height: 800 })
    await page
      .getByRole('dialog')
      .getByRole('button', { name: 'Chọn làm ưu tiên: R3' })
      .press('Enter')
    const reason = page.getByLabel('Lý do ưu tiên')
    await reason.focus()
    await page.keyboard.press('Tab')
    await expect(page.getByRole('button', { name: 'Lưu ưu tiên' })).toBeFocused()
    await page.keyboard.press('Enter')
    await expect(page.getByRole('button', { name: 'Đề xuất bước tiếp theo' })).toBeVisible()
    await page.getByRole('button', { name: 'Tự thêm bước' }).press('Enter')
    await expect(page.getByLabel('Việc cần làm')).toBeVisible()
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
    await page.getByRole('button', { name: 'Bỏ bản nháp' }).press('Enter')
    await expect(page.getByRole('button', { name: 'Tự thêm bước' })).toBeVisible()
  })
}
