import AxeBuilder from '@axe-core/playwright'
import { expect, test } from '@playwright/test'

const mock = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${mock}/reset`, { headers })).ok()).toBe(true)
})
test('navigation, filters and pagination', async ({ page, request, browser }) => {
  console.log(browser.browserType().name(), browser.version())
  await request.post(`${mock}/config`, { headers, data: { dataset: 'large' } })
  await page.goto('/')
  await expect(page.getByRole('heading', { name: 'Mục tiêu', exact: true })).toBeVisible()
  await page.getByRole('button', { name: /Thiết kế REST/ }).click()
  await expect(page.getByRole('heading', { name: 'Thiết kế REST API' })).toBeVisible()
  await page.getByRole('button', { name: 'Tiếp theo' }).click()
  await expect(page).toHaveURL(/cursor=/)
  await page.reload()
  await expect(page.getByRole('button', { name: 'Trang đầu' })).toBeVisible()
  await page.getByRole('combobox').selectOption('paused')
  await expect(page).toHaveURL(/state=paused/)
  await expect(page.getByRole('button', { name: /Tạm dừng/ }).first()).toBeVisible()
})
for (const width of [320, 390, 1280])
  test(`reflow ${width}`, async ({ page }) => {
    await page.setViewportSize({ width, height: 856 })
    await page.goto('/goals')
    await expect(page.getByRole('button', { name: /Thiết kế REST/ })).toBeVisible()
    await page.getByRole('combobox').focus()
    await page.keyboard.press('Tab')
    await expect(page.getByRole('button', { name: /Kiểm thử phần mềm/ })).toBeFocused()
    expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
      width,
    )
    const violations = (await new AxeBuilder({ page }).analyze()).violations
    expect(
      violations.filter((v) => ['critical', 'serious'].includes(v.impact ?? '')).map((v) => v.id),
    ).toEqual([])
  })
test('writes persist across refresh and sanitized logs exclude inputs', async ({
  page,
  request,
}) => {
  const secret = 'synthetic-only-string'
  const result = await request.post('/api/v1/goals', {
    headers: { 'Idempotency-Key': 'goal-test-001', Authorization: `Bearer ${secret}` },
    data: { title: secret, skillContext: null, criteria: [], minutesPerSession: 15 },
  })
  expect(result.status()).toBe(201)
  await page.goto('/goals')
  await expect(page.getByRole('heading', { name: secret })).toBeVisible()
  await page.reload()
  await expect(page.getByRole('heading', { name: secret })).toBeVisible()
  expect(await (await request.get(`${mock}/state`)).text()).not.toContain(secret)
  await request.post(`${mock}/config`, { headers, data: { session: 'expired' } })
  await page.reload()
  await expect(page.getByRole('alert')).toContainText('Phiên đăng nhập')
  await expect(page.getByText(secret)).toHaveCount(0)
})
test('controls and live request history', async ({ page, request }) => {
  await request.post(`${mock}/clear`, { headers })
  await page.goto(mock)
  await page.locator('#dataset').selectOption('empty')
  await expect(page.locator('#status')).toContainText('0 goals')
  const result = await request.get('/api/v1/goals')
  expect((await result.json()).items).toEqual([])
  await expect(page.getByText('listGoals')).toBeVisible()
  await page.getByText('Reset database').click()
  await expect(page.locator('#status')).toContainText('5 goals')
  await page.getByText('Run assessment on g1').click()
  await expect(page.getByText('getAssessmentRun').first()).toBeVisible()
})
