import AxeBuilder from '@axe-core/playwright'
import { expect, test } from '@playwright/test'

const mock = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${mock}/reset`, { headers })).ok()).toBe(true)
})
test.describe('walkthrough', () => {
  test.use({ storageState: { cookies: [], origins: [] } })
  for (const width of [320, 390, 1280])
    test(`public guide at ${width} without accessing private resources`, async ({ page }) => {
      await page.setViewportSize({ width, height: 844 })
      const api: string[] = []
      page.on('request', (r) => {
        if (r.url().includes('/api/v1/')) api.push(r.url())
      })
      await page.goto('/')
      await expect(page.getByRole('heading', { level: 1 })).toContainText('bước luyện tập')
      const guide = page.getByRole('region', { name: 'Hướng dẫn sử dụng' })
      if (width === 390)
        expect((await new AxeBuilder({ page }).analyze()).violations.map((v) => v.id)).toEqual([])
      await page.getByRole('link', { name: 'Xem ví dụ' }).click()
      let previous = 0
      for (const step of ['Mục tiêu', 'Tiêu chí', 'Minh chứng', 'Kế hoạch']) {
        const article = guide.getByRole('article').filter({ hasText: `: ${step}` })
        await article.scrollIntoViewIfNeeded()
        await expect(article).toBeInViewport()
        const top = await article.evaluate((el) => el.getBoundingClientRect().top + window.scrollY)
        expect(top).toBeGreaterThan(previous)
        previous = top
        expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
          width,
        )
      }
      await expect(guide.getByText('Thêm ca kiểm thử với số 6')).toBeVisible()
      expect(api).toEqual([])
      await guide.getByRole('link', { name: 'Tạo tài khoản' }).click()
      await expect(page.getByLabel('Tên hiển thị')).toBeVisible()
      await page.getByRole('button', { name: 'Quay lại đăng nhập' }).click()
      await expect(page.getByRole('button', { name: 'Đăng nhập', exact: true })).toBeVisible()
    })
})
test('mobile menu follows the selected goal and supports keyboard dismissal', async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 844 })
  await page.goto('/')
  const bar = page.getByRole('navigation', { name: 'Điều hướng chính' })
  const more = bar.getByRole('button', { name: 'Thêm' })
  const plan = bar.getByRole('link', { name: 'Kế hoạch' })
  await expect(plan).toHaveAttribute('href', '/plan?goalId=g1')
  await page.getByRole('button', { name: /Thiết kế REST/ }).click()
  await expect(plan).not.toHaveAttribute('href', '/plan?goalId=g1')
  const target = await plan.getAttribute('href')
  expect(target).toMatch(/^\/plan\?goalId=.+/)
  await plan.click()
  await expect(page).toHaveURL(target ?? '')
  await expect(plan).toHaveAttribute('aria-current', 'page')
  await expect(bar.getByRole('link', { name: 'Minh chứng' })).toHaveAttribute(
    'href',
    target?.replace('/plan', '/evidence') ?? '',
  )
  await more.focus()
  await page.keyboard.press('Enter')
  const dialog = page.getByRole('dialog', { name: 'Thêm' })
  await expect(dialog).toBeVisible()
  await page.keyboard.press('Escape')
  await expect(more).toBeFocused()
  await more.click()
  await dialog.getByRole('link', { name: 'Mục tiêu' }).click()
  await expect(page.getByRole('heading', { name: 'Thiết kế REST API' })).toBeVisible()
  await more.click()
  await dialog.getByRole('link', { name: 'Bộ tiêu chí' }).click()
  await expect(page).toHaveURL(target?.replace('/plan', '/criteria') ?? '')
  await more.click()
  await page.getByRole('link', { name: 'Hướng dẫn' }).click()
  await expect(page.getByRole('link', { name: 'Vào ứng dụng' })).toBeVisible()
  await page.setViewportSize({ width: 1280, height: 844 })
  await page.getByRole('link', { name: 'Vào ứng dụng' }).click()
  await expect(bar).toBeHidden()
  await expect(
    page.getByRole('navigation', { name: 'Không gian' }).getByRole('link', { name: 'Hướng dẫn' }),
  ).toBeVisible()
})
test('empty goals offer a starting point and keep the bottom action reachable', async ({
  page,
  request,
}) => {
  await request.post(`${mock}/config`, { headers, data: { dataset: 'empty' } })
  await page.setViewportSize({ width: 320, height: 568 })
  await page.goto('/goals')
  await page.getByRole('link', { name: 'Xem ví dụ từng bước' }).click()
  await expect(page).toHaveURL('/guide')
})
