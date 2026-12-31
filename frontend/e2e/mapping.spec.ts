import AxeBuilder from '@axe-core/playwright'
import { expect, type Page, test } from '@playwright/test'
import { selectEvidence } from './select-evidence'

const control = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.use({ baseURL: 'http://127.0.0.1:4180' })
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${control}/reset`, { headers })).ok()).toBeTruthy()
})
async function start(page: Page) {
  await page.goto('/evidence?goalId=g1')
  const button = page.getByRole('button', { name: 'Xác nhận gửi AI để đối chiếu' })
  await expect(page.getByRole('button', { name: 'Chọn tiêu chí', exact: true })).toHaveCount(0)
  await selectEvidence(page)
  await expect(page.getByRole('checkbox', { name: /Chung · Bản/ })).toBeChecked()
  await page.getByRole('button', { name: 'Xem phạm vi' }).click()
  await button.click()
}
test('reviews both associations independently and corrects an exclusive end on mobile', async ({
  page,
}) => {
  await page.setViewportSize({ width: 375, height: 812 })
  await start(page)
  const cards = page.getByRole('article')
  await expect(cards).toHaveCount(2, { timeout: 10000 })
  await cards.first().getByText('Xác nhận liên kết', { exact: true }).click()
  await cards.first().getByText('Lưu quyết định').click()
  await expect(cards.first()).toContainText('Quyết định của bạn: Xác nhận')
  const second = cards.nth(1)
  await second.getByText('Từ chối', { exact: true }).click()
  await second.getByText('Lưu quyết định').click()
  await expect(second).toContainText('Quyết định của bạn: Từ chối')
  await second.getByText('Điều chỉnh', { exact: true }).click()
  await second.getByText('Nhập vị trí bằng số').click()
  await second.getByLabel('Kết thúc').fill('5000')
  await expect(second.getByText('Lưu quyết định')).toBeDisabled()
  await second.getByLabel('Kết thúc').fill('9')
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
  expect(
    (
      await new AxeBuilder({ page })
        .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa'])
        .analyze()
    ).violations,
  ).toEqual([])
  await second.getByText('Lưu quyết định').click()
  await expect(second).toContainText('Quyết định của bạn: Điều chỉnh')
  await expect(second.getByRole('blockquote').last()).toContainText(/^Chấp nhậnTrích từ/)
  await expect(second.getByRole('blockquote').first()).toContainText('Chấp nhận từ 1 đến 5')
  await expect(cards.first()).toContainText('Quyết định của bạn: Xác nhận')
})
test('cancels a pending mapping and keeps inputs for a deliberate rerun', async ({
  page,
  request,
}) => {
  await request.post(`${control}/config`, { headers, data: { outcome: 'pending' } })
  await start(page)
  await page.getByText('Dừng lượt').click()
  await expect(page.getByText('Đã hủy đối chiếu.')).toBeVisible()
  await page.getByRole('button', { name: 'Thử lại' }).click()
  await page.getByRole('button', { name: 'Xem phạm vi' }).click()
  await request.post(`${control}/config`, { headers, data: { outcome: 'historical' } })
  await page.getByText('Xác nhận gửi AI để đối chiếu').click()
  await expect(page.getByText(/Kết quả lịch sử/)).toBeVisible({ timeout: 10000 })
  const proposals = page.getByRole('article')
  await expect(proposals.first()).toBeVisible()
  await expect(proposals.getByRole('radio')).toHaveCount(0)
})
test('replays lost admission and decision responses without creating a second run or decision', async ({
  page,
  request,
}) => {
  for (const [pattern, status] of [
    ['**/goals/g1/inference-runs', 202],
    ['**/mapping-proposals/*/decisions', 201],
  ] as const) {
    await page.route(
      pattern,
      async (route) => {
        expect((await route.fetch()).status()).toBe(status)
        await route.abort('failed')
      },
      { times: 1 },
    )
  }
  await start(page)
  await expect(page.getByText(/Không thể bắt đầu/)).toBeVisible()
  await page.getByText('Xác nhận gửi AI để đối chiếu').click()
  const card = page.getByRole('article').first()
  await card.getByText('Xác nhận liên kết', { exact: true }).click()
  await card.getByText('Lưu quyết định').click()
  await expect(card.getByRole('alert')).toContainText('Chưa xác nhận')
  await card.getByText('Lưu quyết định').click()
  await expect(card).toContainText('Quyết định của bạn: Xác nhận')
  await expect(page.getByRole('status').filter({ hasText: 'Đã lưu quyết định.' })).toBeVisible()
  expect((await (await request.get(`${control}/state`)).json()).runs).toBe(1)
})
