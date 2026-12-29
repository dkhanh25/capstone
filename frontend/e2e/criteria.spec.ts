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
test('search the shared catalog and replace a pinned version only after confirmation', async ({
  page,
  request,
}) => {
  await page.goto('/goals')
  await page.locator('.goal-more summary').click()
  await page.getByRole('link', { name: 'Xem bộ tiêu chí' }).click()
  const search = page.getByLabel('Tìm tiêu chí')
  await search.fill('zzz')
  await expect(page.getByText('Không có tiêu chí phù hợp.')).toBeVisible()
  await search.fill('Kiểm thử')
  await page.getByRole('button', { name: /phiên bản 0.2/ }).click()
  await page.getByText('Nguồn và lý do điều chỉnh').press('Enter')
  await page.getByText('Mức hỗ trợ và ví dụ').press('Enter')
  await page.getByText('Gắn vào mục tiêu').click()
  await page.getByLabel('Vai trò').selectOption('exploration')
  const read = async () => (await (await request.get('/api/v1/goals/g1')).json()).criteria
  expect((await read())[0].criterionVersionId).toBe('cv1')
  await page.getByRole('button', { name: 'Gắn tiêu chí' }).click()
  await expect(page.getByText(/Đã gắn vào mục tiêu \(khám phá\)/)).toBeVisible()
  expect(await read()).toMatchObject([{ criterionVersionId: 'cv2', role: 'exploration' }])
})
test('create, retry after response loss, pin and revise a private criterion on mobile', async ({
  page,
  request,
}) => {
  await page.setViewportSize({ width: 320, height: 840 })
  await page.goto('/criteria?goalId=g2&tab=personal')
  await page.getByText('Tạo tiêu chí cá nhân').press('Enter')
  await page.getByText('Lưu tiêu chí').click()
  await expect(page.getByText('Nhập tên tiêu chí.')).toBeVisible()
  await page.getByLabel('Tên tiêu chí').fill('Đầu vào API')
  await page.getByLabel('Điều kiện 1').fill('Trả về mã 400')
  await page.getByText('Thêm điều kiện').click()
  await page.getByLabel('Điều kiện 2').fill('Nêu tên trường')
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
  expect(
    (
      await new AxeBuilder({ page })
        .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa'])
        .analyze()
    ).violations,
  ).toEqual([])
  await page.route(
    '**/api/v1/personal-criteria',
    async (route) => {
      expect((await route.fetch()).status()).toBe(201)
      await route.abort('failed')
    },
    { times: 1 },
  )
  await page.getByText('Lưu tiêu chí').click()
  await expect(page.getByRole('alert')).toContainText('Chưa xác nhận')
  await page.getByText('Lưu tiêu chí').click()
  await expect(page.getByText(/Đã lưu bản 1/)).toBeVisible()
  await page.getByText('Gắn vào mục tiêu').click()
  await page.getByRole('button', { name: 'Gắn tiêu chí' }).click()
  await expect(page.getByText(/Đã gắn vào mục tiêu \(tiêu chí chính\)/)).toBeVisible()
  await page.getByText('Tạo phiên bản mới').click()
  await page.getByLabel('Tên tiêu chí').fill('Bản chỉnh sửa')
  await page.getByText('Lưu phiên bản').click()
  await expect(page.getByText(/Đã lưu bản 2/)).toBeVisible()
  await page.reload()
  await expect(page.getByRole('article')).toHaveCount(2)
  await expect(page.getByRole('article').last()).toContainText(
    /Đã gắn vào mục tiêu \(tiêu chí chính\)/,
  )
  expect((await (await request.get('/api/v1/goals/g2')).json()).criteria[0].versionLabel).toBe('1')
})
test('keeps the role and concurrent goal edits when reconfirming a stale assignment', async ({
  page,
  request,
}) => {
  await page.goto('/criteria?goalId=g2')
  await page.getByText('Gắn vào mục tiêu').click()
  await page.getByLabel('Vai trò').selectOption('exploration')
  const path = '/api/v1/goals/g2'
  const initial = await request.get(path)
  expect(
    (
      await request.patch(path, {
        headers: { 'If-Match': initial.headers().etag ?? '' },
        data: { title: 'Mục tiêu vừa sửa' },
      })
    ).status(),
  ).toBe(200)
  const confirm = page.getByRole('button', { name: 'Gắn tiêu chí' })
  await confirm.click()
  await expect(confirm).toBeDisabled()
  await page.getByText('Tải lại mục tiêu').click()
  await expect(page.getByLabel('Vai trò')).toHaveValue('exploration')
  await confirm.click()
  await expect(page.getByText(/Đã gắn vào mục tiêu \(khám phá\)/)).toBeVisible()
  expect(await (await request.get(path)).json()).toMatchObject({
    title: 'Mục tiêu vừa sửa',
    criteria: [{ role: 'exploration' }],
  })
})
