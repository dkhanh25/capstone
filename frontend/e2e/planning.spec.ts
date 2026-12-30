import AxeBuilder from '@axe-core/playwright'
import { expect, type Page, test } from '@playwright/test'
import { selectEvidence } from './select-evidence'

const control = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.use({ baseURL: 'http://127.0.0.1:4180' })
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${control}/reset`, { headers })).ok()).toBeTruthy()
})
async function priority(page: Page) {
  await page.goto('/evidence?goalId=g1')
  await selectEvidence(page)
  await page.getByLabel('Đánh giá trực tiếp').check()
  await page.getByRole('button', { name: 'Xem phạm vi' }).click()
  await page.getByText('Xác nhận gửi AI để đánh giá').click()
  await expect(page).toHaveURL(/assessments\?.*assessmentId=/, { timeout: 15000 })
  await page.getByRole('button', { name: /^R3/ }).click()
  await page.getByRole('button', { name: 'Chọn làm ưu tiên' }).click()
  await page.getByRole('dialog').getByRole('button', { name: 'Chọn làm ưu tiên: R3' }).click()
  await page.getByLabel('Lý do ưu tiên').fill('Cần kiểm tra biên trên')
  await page.getByText('Lưu ưu tiên').click()
  await expect(page.getByRole('dialog').getByText('Đã lưu ưu tiên.')).toBeVisible()
}
async function fill(page: Page) {
  await page.getByLabel('Việc cần làm').fill('Kiểm tra giá trị 6')
  await page.getByLabel('Kết quả mong đợi').fill('Từ chối 6')
  await page.getByLabel('Điều kiện hoàn thành').fill('Chạy kiểm thử')
}
test('discard keeps priority and a lost save appends a linked step once', async ({
  page,
  request,
}) => {
  await page.setViewportSize({ width: 375, height: 812 })
  await priority(page)
  const actions = '/api/v1/goals/g1/actions'
  const before = await (await request.get(actions)).json()
  await page.getByText('Bỏ bản nháp').click()
  await expect(page.getByText(/Ưu tiên hiện tại:.*Cần kiểm tra/)).toBeVisible()
  await page.getByText('Soạn từ ưu tiên').click()
  await fill(page)
  await page.getByLabel(/Số phút dự kiến/).fill('0')
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText('Nhập số phút nguyên dương.')).toBeVisible()
  await page.getByLabel(/Số phút dự kiến/).fill('15')
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
  expect(
    (
      await new AxeBuilder({ page })
        .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa'])
        .analyze()
    ).violations,
  ).toEqual([])
  await page.route(
    '**/goals/g1/plan-revisions',
    async (route) => {
      expect((await route.fetch()).status()).toBe(201)
      await route.abort('failed')
    },
    { times: 1 },
  )
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText(/Chưa lưu được bước/)).toBeVisible()
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText(/Đã thêm bước/)).toBeVisible()
  const after = await (await request.get(actions)).json()
  expect(after.items).toHaveLength(before.items.length + 1)
  expect(after.items.at(-1).sourcePriority.reason).toBe('Cần kiểm tra biên trên')
})
test('preserves drafts on plan conflicts and requires an explicit new base', async ({
  page,
  request,
}) => {
  await page.goto('/plan?goalId=g1')
  await page.getByRole('button', { name: 'Thêm bước' }).click()
  await fill(page)
  const other = await request.post('/api/v1/goals/g1/plan-revisions', {
    headers: { 'Idempotency-Key': 'other' },
    data: {
      priorityId: null,
      expectedPlanRevisionId: 'plan-r4',
      step: { task: 'Thay đổi ở tab khác', expectedOutput: 'a', completionCondition: 'b' },
    },
  })
  expect(other.status()).toBe(201)
  const save = page.getByRole('dialog').getByRole('button', { name: 'Lưu bước' })
  await save.click()
  await expect(page.getByRole('alert')).toContainText('Kế hoạch đã thay đổi')
  await expect(page.locator('button').getByText('Thay đổi ở tab khác')).toBeVisible()
  await expect(page.getByLabel('Việc cần làm')).toHaveValue('Kiểm tra giá trị 6')
  await expect(save).toBeDisabled()
  await page.getByText('Dùng phiên bản mới').click()
  await save.click()
  await expect(page.getByText(/Đã thêm bước/)).toBeVisible()
})
test('never silently detaches an obsolete priority', async ({ page, request }) => {
  await priority(page)
  await fill(page)
  const e = await (await request.get('/api/v1/evidence/e1/revisions')).json()
  expect(
    (
      await request.patch('/api/v1/evidence/e1', {
        headers: { 'If-Match': e.etag },
        data: { title: 'New' },
      })
    ).status(),
  ).toBe(200)
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText(/Căn cứ đã thay đổi/)).toBeVisible()
  await page.getByText('Tiếp tục thủ công').click()
  await expect(page.getByLabel('Việc cần làm')).toHaveValue('Kiểm tra giá trị 6')
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText(/Đã thêm bước/)).toBeVisible()
  expect(
    (await (await request.get('/api/v1/goals/g1/actions')).json()).items.at(-1).sourcePriority,
  ).toBeNull()
})
