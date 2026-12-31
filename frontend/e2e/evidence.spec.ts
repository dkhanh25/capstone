import AxeBuilder from '@axe-core/playwright'
import { expect, test } from '@playwright/test'
import evidence from '../../contracts/uc02-evidence/fixture.json' with { type: 'json' }

test.beforeEach(async ({ request }) => {
  expect(
    (
      await request.post('http://127.0.0.1:4100/__mock/reset', {
        headers: { 'X-Mock-Control': '1' },
      })
    ).ok(),
  ).toBe(true)
})
test('UC02 contract, replay, errors, revision order and privacy', async ({ request }) => {
  const { path, headers, body } = evidence.scenarios.create.request
  const post = () => request.post(path, { headers, data: body })
  const saved = await post()
  expect(saved.status()).toBe(201)
  const first = await saved.json()
  expect(first.etag).toBe(saved.headers().etag)
  expect(await (await post()).json()).toEqual(first)
  expect(
    (await request.post(path, { headers, data: { ...body, title: 'Changed' } })).status(),
  ).toBe(409)
  const list = await (await request.get(`${path}?limit=1`)).json()
  expect(list.items[0]).not.toHaveProperty('text')
  expect(list.nextCursor).toBeTruthy()
  expect((await request.get(`${path}?sourceKind=practice`)).status()).toBe(200)
  const url = `/api/v1/evidence/${first.id}`
  const patch = (data: object) => request.patch(url, { headers: { 'If-Match': first.etag }, data })
  expect((await patch({ sourceKind: 'project' })).status()).toBe(422)
  expect((await patch({ referenceUrl: 'http://test' })).status()).toBe(422)
  expect((await patch({ text: 'Revision two' })).status()).toBe(200)
  expect((await patch({ text: 'Stale' })).status()).toBe(412)
  expect((await (await request.get(`${url}/revisions`)).json()).items[1]).toEqual(first.current)
  expect(await (await request.get('http://127.0.0.1:4100/__mock/state')).text()).not.toContain(
    body.text,
  )
})
test('navigate, save a reported opinion after a lost response, edit and inspect the original', async ({
  page,
  request,
}) => {
  await page.goto('/goals')
  await page.locator('.goal-more summary').click()
  await page.getByRole('link', { name: 'Minh chứng (3)' }).click()
  await expect(page.getByRole('button', { name: /Kiểm thử biên dưới/ })).toBeVisible()
  await page.getByRole('button', { name: 'Đang dùng', exact: true }).click()
  await expect(page).toHaveURL(/inUse=true/)
  await page.getByRole('button', { name: 'Thêm minh chứng' }).click()
  const dialog = page.getByRole('dialog')
  await dialog.getByLabel('Loại nguồn').selectOption('reported_opinion')
  await dialog.getByLabel('Tên minh chứng').fill('Nhận xét API')
  await dialog.getByLabel('Nội dung').fill('Nhận xét gốc')
  await page.route(
    '**/goals/g1/evidence',
    async (route) => {
      expect((await route.fetch()).status()).toBe(201)
      await route.abort('failed')
    },
    { times: 1 },
  )
  await dialog.getByRole('button', { name: 'Lưu minh chứng' }).click()
  await expect(dialog.getByRole('alert')).toContainText('Chưa xác nhận')
  await dialog.getByRole('button', { name: 'Lưu minh chứng' }).click()
  await expect(page.getByRole('heading', { name: 'Nhận xét API' })).toBeVisible()
  expect((await (await request.get('/api/v1/goals/g1/evidence')).json()).items).toHaveLength(4)
  const reopen = async () => {
    await dialog.getByRole('button', { name: 'Về danh sách' }).click()
    await page.getByRole('button', { name: /Nhận xét API/ }).click()
  }
  await reopen()
  await page.getByRole('button', { name: 'Chỉnh sửa' }).click()
  await expect(dialog.getByLabel('Loại nguồn')).toBeDisabled()
  await dialog.getByLabel('Nội dung').fill('Bản cập nhật')
  await dialog.getByRole('button', { name: 'Lưu minh chứng' }).click()
  await reopen()
  await expect(page.getByText('Bản cập nhật')).toBeVisible()
  await page.reload()
  await page.getByRole('button', { name: /Nhận xét API/ }).click()
  await page.getByLabel('Phiên bản minh chứng').selectOption({ label: 'Bản 1' })
  await expect(page.getByText('Nhận xét gốc')).toBeVisible()
  await expect(page.getByRole('button', { name: 'Chỉnh sửa' })).toHaveCount(0)
})
for (const width of [320, 390, 1280])
  test(`evidence keyboard and reflow ${width}`, async ({ page }) => {
    await page.setViewportSize({ width, height: 830 })
    await page.goto('/evidence?goalId=g1')
    await expect(page.getByRole('button', { name: /Kiểm thử biên dưới/ })).toBeVisible()
    expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
      width,
    )
    const add = page.getByRole('button', { name: 'Thêm minh chứng' })
    await add.focus()
    await page.keyboard.press('Enter')
    const dialog = page.getByRole('dialog')
    await expect(dialog.getByLabel('Tên minh chứng')).toBeFocused()
    await dialog.getByRole('button', { name: 'Lưu minh chứng' }).click()
    await expect(dialog.getByLabel('Tên minh chứng')).toBeFocused()
    expect(await dialog.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
    const scan = await new AxeBuilder({ page }).analyze()
    expect(
      scan.violations
        .filter((v) => ['serious', 'critical'].includes(v.impact ?? ''))
        .map((v) => v.id),
    ).toEqual([])
    await page.keyboard.press('Escape')
    await expect(add).toBeFocused()
  })
