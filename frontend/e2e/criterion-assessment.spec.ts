import { expect, test } from '@playwright/test'
import { selectEvidence } from './select-evidence'

test.beforeEach(async ({ request }) => {
  expect(
    (
      await request.post('http://127.0.0.1:4100/__mock/reset', {
        headers: { 'X-Mock-Control': '1' },
      })
    ).ok(),
  ).toBeTruthy()
})
for (const width of [320, 390, 1280]) {
  test(`attach a target without losing selected evidence at ${width}px`, async ({ page }) => {
    await page.setViewportSize({ width, height: 844 })
    await page.goto('/today?goalId=g2')
    await page.getByRole('link', { name: 'Chọn tiêu chí' }).click()
    await expect(page).toHaveURL(/criteria\?goalId=g2$/)
    await page.getByRole('button', { name: 'Gắn vào mục tiêu' }).click()
    await page.getByLabel('Vai trò').selectOption('exploration')
    await page.getByRole('button', { name: 'Gắn tiêu chí' }).click()
    await expect(page.getByText('Đã gắn vào mục tiêu (khám phá)')).toBeVisible()
    await expect(page.getByRole('link', { name: 'Chọn minh chứng' })).toHaveCount(0)
    await page.getByRole('button', { name: 'Đổi vai trò' }).click()
    await page.getByLabel('Vai trò').selectOption('target')
    await page.getByRole('button', { name: 'Gắn tiêu chí' }).click()
    await page.getByRole('link', { name: 'Chọn minh chứng' }).click()
    await expect(page).toHaveURL(/evidence\?goalId=g2$/)
    await page.goto('/criteria?goalId=g1')
    await page.getByRole('button', { name: /phiên bản 0\.1/ }).click()
    await page.getByRole('button', { name: 'Đổi vai trò' }).click()
    await page.getByLabel('Vai trò').selectOption('exploration')
    await page.getByRole('button', { name: 'Gắn tiêu chí' }).click()
    await expect(page.getByText('Đã gắn vào mục tiêu (khám phá)')).toBeVisible()
    await page.goto('/evidence?goalId=g1')
    await selectEvidence(page)
    await page.getByRole('button', { name: 'Chọn từ bộ tiêu chí chung' }).click()
    await page.getByRole('button', { name: /phiên bản 0\.1/ }).click()
    await page.getByRole('button', { name: 'Đổi vai trò' }).click()
    await page.getByLabel('Vai trò').selectOption('target')
    await page.getByRole('button', { name: 'Gắn tiêu chí' }).click()
    // Attaching a target selects it automatically when the goal update completes.
    const target = page.getByRole('checkbox', { name: /Chung · Bản 0\.1/ })
    await expect(target).toBeEnabled()
    await expect(target).toBeChecked()
    await page.getByRole('button', { name: 'Xem phạm vi' }).click()
    await expect(page.getByText(/, bản 8/)).toBeVisible()
    await expect(page.getByRole('button', { name: 'Xác nhận gửi AI để đánh giá' })).toBeEnabled()
    expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
      width,
    )
  })
}
