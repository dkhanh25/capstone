import AxeBuilder from '@axe-core/playwright'
import { expect, test } from '@playwright/test'

const mock = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${mock}/reset`, { headers })).ok()).toBe(true)
})
test('today offers a way to start in an empty workspace', async ({ page, request }) => {
  await request.post(`${mock}/config`, { headers, data: { dataset: 'empty' } })
  await page.goto('/today')
  await expect(page.getByRole('link', { name: 'Chọn hoặc tạo mục tiêu' })).toHaveAttribute(
    'href',
    '/goals',
  )
})
test('a paused or closed goal never suggests work from another plan', async ({ page }) => {
  const plans: string[] = []
  page.on('request', (r) => {
    if (r.url().includes('/actions')) plans.push(r.url())
  })
  for (const [id, title] of [
    ['g4', 'Mục tiêu đang tạm dừng'],
    ['g5', 'Mục tiêu đã đóng'],
  ] as const) {
    await page.goto(`/today?goalId=${id}`)
    await expect(page.getByRole('heading', { name: title })).toBeVisible()
    await expect(page.getByRole('link', { name: 'Xem trạng thái mục tiêu' })).toHaveAttribute(
      'href',
      `/goals?goalId=${id}`,
    )
  }
  expect(plans).toEqual([])
})
for (const width of [320, 1280]) {
  test(`switch goals without carrying over other filters at ${width}`, async ({
    page,
    request,
  }) => {
    await request.post(`${mock}/config`, { headers, data: { dataset: 'large' } })
    await page.setViewportSize({ width, height: 844 })
    await page.goto('/today')
    const change = page.getByRole('button', { name: 'Đổi mục tiêu' })
    const sheet = page.getByRole('dialog')
    await change.click()
    await sheet.getByRole('button', { name: 'Tiếp theo' }).click()
    await sheet.getByRole('link', { name: /Mục tiêu 6 / }).click()
    await expect(page).toHaveURL(/today\?goalId=g6$/)
    await expect(page.getByRole('link', { name: 'Lên kế hoạch' })).toHaveAttribute(
      'href',
      '/plan?goalId=g6',
    )
    expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
      width,
    )
    if (width === 320)
      expect((await new AxeBuilder({ page }).analyze()).violations.map((v) => v.id)).toEqual([])
    await page.getByRole('link', { name: 'Lên kế hoạch' }).click()
    await change.click()
    await sheet.getByRole('link', { name: /Thiết kế REST/ }).click()
    await expect(page).toHaveURL(/plan\?goalId=g2$/)
    await page.goto('/evidence?goalId=g2&sourceKind=reflection')
    await change.click()
    await sheet.getByRole('link', { name: /Kiểm thử phần mềm/ }).click()
    await expect(page).toHaveURL(/evidence\?goalId=g1$/)
  })
}

test('today and goals retain the document, show the Eterate print and respect motion settings', async ({
  page,
}) => {
  await page.setViewportSize({ width: 390, height: 844 })
  await page.goto('/today?goalId=g1')
  const hero = page.locator('.iteration')
  await expect(hero.getByRole('heading')).toBeVisible()
  await expect
    .poll(() => hero.locator('img').evaluate((img) => (img as HTMLImageElement).naturalWidth))
    .toBeGreaterThan(0)
  await expect(hero).toContainText('2/2')
  const marker = await page.evaluate(() => performance.timeOrigin)
  const nav = page.getByRole('navigation', { name: 'Điều hướng chính' })
  await nav.getByRole('link', { name: 'Mục tiêu' }).click()
  await expect(page.locator('.goal-cover')).toBeVisible()
  expect(await page.evaluate(() => performance.timeOrigin)).toBe(marker)
  await page.locator('.goal-choices button').nth(1).click()
  await expect(page.getByRole('region', { name: 'Chi tiết mục tiêu' })).toBeFocused()
  await expect
    .poll(() =>
      page.locator('.goal-cover').evaluate((element) => element.getBoundingClientRect().top),
    )
    .toBeLessThan(100)
  await page.emulateMedia({ reducedMotion: 'reduce' })
  await page.locator('.return-to-goals').click()
  await expect(page.locator('.goal-choices button').nth(1)).toBeFocused()
  await expect(page.locator('.goal-choices button').nth(1)).toBeInViewport()
  await nav.getByRole('link', { name: 'Hôm nay' }).click()
  await expect(hero).toBeVisible()
  expect(await hero.locator('img').evaluate((img) => getComputedStyle(img).animationName)).toBe(
    'none',
  )
  expect(await page.evaluate(() => performance.timeOrigin)).toBe(marker)
})
