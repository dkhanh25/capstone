import AxeBuilder from '@axe-core/playwright'
import { expect, test } from '@playwright/test'

test.use({ baseURL: 'http://127.0.0.1:4180' })
test.beforeEach(async ({ request }) => {
  expect(
    (
      await request.post('http://127.0.0.1:4100/__mock/reset', {
        headers: { 'X-Mock-Control': '1' },
      })
    ).ok(),
  ).toBeTruthy()
})
test('a blocked review survives a lost response, does not pause work or reassess, and resumes on reload', async ({
  page,
  request,
}) => {
  await page.setViewportSize({ width: 390, height: 844 })
  await page.goto('/plan?goalId=g1')
  await page.getByRole('link', { name: 'Tổng kết và lịch sử' }).click()
  const actions = '/api/v1/goals/g1/actions'
  const before = await (await request.get(actions)).json()
  await page.getByText('Viết tổng kết').press('Enter')
  await page.getByRole('combobox', { name: 'Phạm vi', exact: true }).selectOption('a3')
  await page.getByLabel('Tình hình thực tế').selectOption('blocked')
  const obstacles = page.getByLabel(/Trở ngại \(không/)
  await obstacles.fill('Máy chủ chưa sẵn sàng')
  await page.getByLabel('Dự định tiếp theo').selectOption('reassess')
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
  expect(
    (
      await new AxeBuilder({ page })
        .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa'])
        .analyze()
    ).violations,
  ).toEqual([])
  await page.route(
    '**/goals/g1/reviews',
    async (route) => {
      expect((await route.fetch()).status()).toBe(201)
      await route.abort('failed')
    },
    { times: 1 },
  )
  await page.getByText('Lưu tổng kết').click()
  await expect(page.getByRole('alert')).toContainText('Chưa lưu được')
  await expect(obstacles).toHaveValue('Máy chủ chưa sẵn sàng')
  await page.getByRole('button', { name: 'Lưu tổng kết' }).click()
  await expect(page.getByText(/Đã lưu tổng kết/)).toBeVisible()
  await page.reload()
  await expect(page.getByText(/Trở ngại · Máy chủ/)).toBeVisible()
  await expect(page.getByText('Đã ghi tổng kết')).toHaveCount(1)
  expect(await (await request.get(actions)).json()).toEqual(before)
  expect((await (await request.get('http://127.0.0.1:4100/__mock/state')).json()).runs).toBe(0)
})
test('retains reflection across a plan conflict and requires explicit confirmation', async ({
  page,
  request,
}) => {
  await page.goto('/history?goalId=g2')
  await page.getByText('Viết tổng kết').click()
  await page.getByLabel('Tình hình thực tế').selectOption('not_started')
  const field = page.getByLabel(/Điều đã học/)
  await field.fill('Chưa có dữ liệu')
  expect(
    (
      await request.post('/api/v1/goals/g2/actions', {
        headers: { 'Idempotency-Key': 'append' },
        data: {
          expectedPlanRevisionId: null,
          step: { task: 'Bước mới', expectedOutput: 'X', completionCondition: 'Y' },
        },
      })
    ).status(),
  ).toBe(201)
  await page.getByRole('button', { name: 'Lưu tổng kết' }).click()
  await expect(page.getByRole('button', { name: 'Dùng kế hoạch mới' })).toBeVisible()
  await expect(field).toHaveValue('Chưa có dữ liệu')
  await page.getByRole('button', { name: 'Dùng kế hoạch mới' }).click()
  await page.getByRole('button', { name: 'Lưu tổng kết' }).click()
  await expect(page.getByText(/Đã lưu tổng kết/)).toBeVisible()
})
