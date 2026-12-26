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
test('manual action, result replay, completion, reopening and pause origin', async ({
  page,
  request,
}) => {
  await page.setViewportSize({ width: 320, height: 840 })
  await page.goto('/plan?goalId=g2')
  await page.getByRole('button', { name: 'Thêm bước thủ công' }).press('Enter')
  await page.getByLabel('Việc cần làm').fill('Viết kiểm thử')
  await page.getByLabel('Kết quả mong đợi').fill('Ca biên')
  await page.getByLabel('Điều kiện hoàn thành').fill('Chạy thành công')
  await page.getByText('Thêm vào kế hoạch').click()
  const card = page.getByRole('article')
  const event = async (name: string) => {
    await card.getByRole('button', { name, exact: true }).click()
    await card.getByRole('button', { name: 'Xác nhận' }).click()
  }
  await event('Bắt đầu')
  await card.getByText('Ghi trở ngại').click()
  await card.getByLabel('Lý do gặp trở ngại').fill('Thiếu môi trường')
  await card.getByRole('button', { name: 'Xác nhận' }).click()
  await event('Tạm dừng')
  await event('Tiếp tục')
  await expect(card).toContainText('Thiếu môi trường')
  await event('Tiếp tục làm')
  await card.getByText('Ghi kết quả').click()
  await card.getByLabel('Ghi chú kết quả').fill('Đã chạy')
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
  expect(
    (
      await new AxeBuilder({ page })
        .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa'])
        .analyze()
    ).violations,
  ).toEqual([])
  await page.route(
    '**/actions/*/results',
    async (route) => {
      expect((await route.fetch()).status()).toBe(201)
      await route.abort('failed')
    },
    { times: 1 },
  )
  await card.getByRole('button', { name: 'Xác nhận' }).click()
  await expect(card.getByRole('alert')).toBeVisible()
  await card.getByRole('button', { name: 'Xác nhận' }).click()
  await expect(card).toContainText('Đã ghi kết quả')
  const read = async () => (await (await request.get('/api/v1/goals/g2/actions')).json()).items[0]
  const before = await read()
  expect(before.state).toBe('in_progress')
  await card.getByRole('button', { name: 'Hoàn thành', exact: true }).click()
  await card.getByLabel('Dùng kết quả đã ghi').check()
  await card.getByRole('button', { name: 'Xác nhận' }).click()
  await event('Mở lại')
  await expect(card).toContainText('Đã lên kế hoạch')
  expect((await read()).latestResult).toEqual(before.latestResult)
})
test('stale edit requires comparison before retry and preserves unrelated edits', async ({
  page,
  request,
}) => {
  await page.goto('/plan?goalId=g1')
  const card = page.getByRole('article').last()
  await card.getByText('Sửa bước').click()
  await card.getByLabel('Việc cần làm').fill('Chỉnh sửa cục bộ')
  const action = (await (await request.get('/api/v1/goals/g1/actions')).json()).items.at(-1)
  expect(
    (
      await request.patch(`/api/v1/actions/${action.id}`, {
        headers: { 'If-Match': action.etag },
        data: { expectedOutput: 'Cập nhật từ tab khác' },
      })
    ).status(),
  ).toBe(200)
  await card.getByRole('button', { name: 'Xác nhận' }).click()
  await expect(card.getByLabel('Việc cần làm')).toHaveValue('Chỉnh sửa cục bộ')
  await card.getByText('Dùng bản mới làm mốc').click()
  await card.getByRole('button', { name: 'Xác nhận' }).click()
  await expect(card.getByRole('heading', { name: 'Chỉnh sửa cục bộ' })).toBeVisible()
  await expect(card).toContainText('Cập nhật từ tab khác')
})
