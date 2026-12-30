import AxeBuilder from '@axe-core/playwright'
import { expect, type Page, test } from '@playwright/test'
import { selectEvidence } from './select-evidence'

const control = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.use({ baseURL: 'http://127.0.0.1:4180' })
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${control}/reset`, { headers })).ok()).toBeTruthy()
})
async function choose(page: Page) {
  await page.goto('/evidence?goalId=g1')
  await selectEvidence(page)
}
test('pins the reviewed link, reads exact findings and disputes without modifying support', async ({
  page,
}) => {
  await page.setViewportSize({ width: 375, height: 812 })
  await choose(page)
  await page.getByRole('button', { name: 'Xem phạm vi' }).click()
  await page.getByText('Xác nhận gửi AI để đối chiếu').click()
  const card = page.getByRole('article').first()
  await card.getByText('Xác nhận liên kết', { exact: true }).click()
  await card.getByText('Lưu quyết định').click()
  await expect(card).toContainText('Quyết định của bạn: Xác nhận')
  await page.getByText('Xác nhận gửi AI để đánh giá').click()
  await page.getByRole('button', { name: 'Xem chi tiết và phản biện' }).click()
  await expect(page.getByText('Một phần', { exact: true })).toBeVisible({ timeout: 10000 })
  await page.locator('summary', { hasText: '(R1)' }).click()
  await expect(page.getByText(/Liên kết bạn đã duyệt/)).toBeVisible()
  await page.getByText('Bạn không đồng ý với kết quả?').click()
  await page.getByLabel('Lý do chưa đồng ý').fill('Xem lại phạm vi kiểm thử')
  await page.getByText('Gửi phản hồi').click()
  await expect(page.getByText(/Đã ghi nhận phản hồi/)).toBeVisible()
  await expect(page.getByText('Một phần', { exact: true })).toBeVisible()
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
  expect(
    (
      await new AxeBuilder({ page })
        .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa'])
        .analyze()
    ).violations,
  ).toEqual([])
})
test('cancels, retries ambiguous submission and reopens insufficient results after reload', async ({
  page,
  request,
}) => {
  await request.post(`${control}/config`, { headers, data: { outcome: 'pending' } })
  await choose(page)
  await page.getByLabel('Đánh giá trực tiếp').check()
  await page.getByRole('button', { name: 'Xem phạm vi' }).click()
  await page.getByText('Xác nhận gửi AI để đánh giá').click()
  await page.getByText('Hủy đánh giá').click()
  await expect(page.getByText('Đã hủy đánh giá.')).toBeVisible()
  await request.post(`${control}/config`, { headers, data: { outcome: 'insufficient' } })
  await page.route(
    '**/goals/g1/inference-runs',
    async (route) => {
      await route.fetch()
      await route.abort('failed')
    },
    { times: 1 },
  )
  await page.getByText('Đánh giá lại').click()
  await expect(page.getByText(/Chưa thể xác nhận yêu cầu/)).toBeVisible()
  await page.getByText('Đánh giá lại').click()
  await expect(
    page
      .getByRole('region', { name: 'Nhận định theo tiêu chí' })
      .getByText(/Chưa đủ minh chứng/)
      .first(),
  ).toBeVisible({
    timeout: 10000,
  })
  await page.reload()
  await expect(
    page
      .getByRole('region', { name: 'Nhận định theo tiêu chí' })
      .getByText(/Chưa đủ minh chứng/)
      .first(),
  ).toBeVisible()
  expect((await (await request.get(`${control}/state`)).json()).runs).toBe(2)
})
