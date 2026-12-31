import { expect, test } from '@playwright/test'
import { selectEvidence } from './select-evidence'

test.use({ baseURL: 'http://127.0.0.1:4180' })
test('open a saved assessment, switch conditions and review its pinned source', async ({
  page,
  request,
}) => {
  test.setTimeout(90000)
  expect(
    (
      await request.post('http://127.0.0.1:4100/__mock/reset', {
        headers: { 'X-Mock-Control': '1' },
      })
    ).ok(),
  ).toBeTruthy()
  await page.goto('/assessments?goalId=g2')
  await expect(page.getByText('Chưa có đánh giá nào cho mục tiêu này.')).toBeVisible({
    timeout: 20000,
  })
  await page.goto('/assessments?goalId=g1')
  await expect(page.locator('#source-er8')).toBeVisible()
  await page.getByRole('link', { name: 'Chọn minh chứng' }).click()
  await selectEvidence(page)
  await page.getByLabel('Đánh giá trực tiếp').check()
  await page.getByRole('button', { name: 'Xem phạm vi' }).click()
  await page.getByText('Xác nhận gửi AI để đánh giá').click()
  let failedOnce = false
  await page.route(
    '**/goals/g1/evidence?limit=100',
    async (route) => {
      failedOnce = true
      await route.fulfill({ status: 503, json: { code: 'unavailable' } })
    },
    { times: 1 },
  )
  await expect(page).toHaveURL(/assessments\?.*assessmentId=/, { timeout: 15000 })
  const source = page.locator('#source-er8')
  await expect(source).toContainText('Kiểm thử biên dưới', { timeout: 20000 })
  expect(failedOnce).toBe(true)
  const card = page.getByRole('region', { name: 'Nhận định theo tiêu chí' })
  for (const width of [390, 320, 1280]) {
    await page.setViewportSize({ width, height: 856 })
    const left = await source.boundingBox(),
      right = await card.boundingBox()
    if (!left || !right) throw Error('Missing findings layout')
    expect(width > 960 ? left.x < right.x : left.y > right.y).toBe(true)
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
  }
  const first = card.getByRole('button', { name: /^R1/ })
  const second = card.getByRole('button', { name: /^R2/ })
  await card.getByRole('button', { name: /^R3/ }).click()
  await expect(card.getByRole('button', { name: 'Chọn làm ưu tiên' })).toBeVisible()
  await first.click()
  await second.click()
  await expect(first).toHaveAttribute('aria-expanded', 'false')
  await expect(second).toHaveAttribute('aria-expanded', 'true')
  await second.click()
  await expect(second).toHaveAttribute('aria-expanded', 'false')
  await page.setViewportSize({ width: 390, height: 856 })
  const review = card.getByRole('button', { name: 'Kiểm tra liên kết' })
  await review.click()
  await expect(page.getByRole('dialog', { name: 'Rà soát liên kết' })).toContainText(
    'Kiểm thử biên dưới · v8',
  )
  await page.keyboard.press('Escape')
  await expect(review).toBeFocused()
  await page.getByRole('button', { name: 'Xem chi tiết và phản biện' }).click()
  const feedback = page.getByRole('dialog', { name: 'Chi tiết và phản biện' })
  await expect(feedback.getByText('Bạn không đồng ý với kết quả?')).toBeVisible()
  await feedback.getByRole('button', { name: 'Đóng', exact: true }).click()
  await card.getByRole('link', { name: /SWE-TST-02/ }).click()
  await expect(page.getByRole('heading', { name: 'Bộ tiêu chí' })).toBeVisible()
  await page.getByRole('link', { name: 'Xem nhận định của tôi' }).click()
  await expect(source).toBeVisible({ timeout: 15000 })
})

test('review a real draft separately from publication', async ({ page, request }) => {
  const mock = 'http://127.0.0.1:4100/__mock'
  const headers = { 'X-Mock-Control': '1' }
  await request.post(`${mock}/reset`, { headers })
  await request.post(`${mock}/config`, { headers, data: { role: 'operator' } })
  try {
    await page.goto('/catalog?review=true')
    await page.getByRole('button', { name: 'Tạo phiên bản mới' }).first().click()
    await page.getByLabel('Nhãn phiên bản').fill('88.5')
    await page.getByRole('button', { name: 'Lưu bản nháp' }).click()
    await page.getByRole('button', { name: 'Rà soát bản nháp' }).click()
    const dialog = page.getByRole('dialog')
    await dialog.getByLabel('Vai trò người rà soát').fill('Rà soát nội bộ')
    await dialog.getByLabel('Nhận xét').fill('Đã kiểm tra.')
    await dialog.getByLabel('Kết luận').selectOption('approved')
    await dialog.getByRole('button', { name: 'Rà soát 88.5' }).click()
    await expect(dialog).toContainText('Đã ghi rà soát')
    await dialog.getByRole('button', { name: 'Về bộ tiêu chí' }).click()
    await expect(page.getByRole('button', { name: 'Công bố phiên bản' })).toBeVisible()
  } finally {
    await request.post(`${mock}/reset`, { headers })
  }
})
