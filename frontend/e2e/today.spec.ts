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
  await nav.getByRole('button', { name: 'Thêm' }).click()
  await page.getByRole('dialog').getByRole('link', { name: 'Mục tiêu' }).click()
  await expect(page.locator('.goal-cover')).toBeVisible()
  expect(await page.evaluate(() => performance.timeOrigin)).toBe(marker)
  await page.locator('.goal-choices button').nth(1).click()
  await expect(page.getByRole('region', { name: 'Chi tiết mục tiêu' })).toBeFocused()
  const choices = page.locator('.goal-choices')
  const detail = page.getByRole('region', { name: 'Chi tiết mục tiêu' })
  await expect(detail.getByRole('heading', { name: 'Thiết kế REST API' })).toBeVisible()
  await expect(detail).toBeInViewport({ ratio: 1 })
  expect(await choices.evaluate((el) => el.getBoundingClientRect().bottom)).toBeLessThan(
    await detail.evaluate((el) => el.getBoundingClientRect().top),
  )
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
test('long step titles stay compact in summaries and open in full', async ({ page }) => {
  const task =
    'Chọn một quy tắc kiểm tra có từ hai kết quả trở lên, ' +
    'ghi lại các kết quả có thể xảy ra và viết một ca kiểm thử cho từng kết quả. ' +
    'Mỗi ca cần có một giá trị đầu vào cụ thể và kết quả mong đợi tương ứng.'
  await page.goto('/plan?goalId=g2')
  await page.getByRole('button', { name: 'Thêm bước' }).click()
  const form = page.getByRole('dialog')
  await form.getByLabel('Việc cần làm').fill(task)
  await form.getByLabel('Kết quả mong đợi').fill('Một bảng các ca kiểm thử.')
  await form.getByLabel('Điều kiện hoàn thành').fill('Mỗi kết quả có ít nhất một ví dụ.')
  await form.getByRole('button', { name: 'Lưu bước' }).click()
  const row = page.locator('button strong').filter({ hasText: task })
  await expect(row).toHaveText(task)
  await expect(row).toHaveCSS('-webkit-line-clamp', '2')
  await expect(page.getByRole('article').getByRole('heading', { name: task })).toBeVisible()
  await page.goto('/today?goalId=g2')
  const title = page.locator('.iteration').getByRole('heading', { name: task })
  await expect(title).toHaveAttribute('title', task)
  for (const width of [1920, 390, 320]) {
    await page.setViewportSize({ width, height: 820 })
    await expect(title).toHaveCSS('-webkit-line-clamp', '3')
    const size = await title.evaluate((el) => ({
      lines: el.getBoundingClientRect().height / parseFloat(getComputedStyle(el).lineHeight),
      clipped: el.scrollHeight > el.clientHeight,
      overflow: document.documentElement.scrollWidth > innerWidth,
    }))
    expect(size.lines).toBeLessThanOrEqual(3.05)
    expect(size.clipped).toBe(true)
    expect(size.overflow).toBe(false)
  }
  await page.getByRole('button', { name: 'Mở bước luyện' }).click()
  await expect(page.getByRole('dialog').getByRole('heading', { name: task })).toHaveText(task)
})

test('practice and finish a step from Today without leaving the goal or asking AI', async ({
  page,
}) => {
  await page.setViewportSize({ width: 320, height: 760 })
  const inference: string[] = []
  page.on('request', (r) => {
    if (r.url().includes('/inference-runs')) inference.push(r.url())
  })
  await page.goto('/plan?goalId=g2')
  await page.getByRole('button', { name: 'Thêm bước' }).click()
  await page.getByLabel('Việc cần làm').fill('Kiểm tra ngưỡng miễn phí giao hàng')
  await page.getByLabel('Kết quả mong đợi').fill('Hai ca sát ngưỡng')
  await page.getByLabel('Điều kiện hoàn thành').fill('Ghi rõ phí của từng đơn')
  await page.getByText('Lưu bước').click()
  await expect(page.getByRole('article')).toContainText('Hai ca sát ngưỡng')
  await page.goto('/today?goalId=g2')
  const click = (name: string) => page.getByRole('button', { name, exact: true }).click()
  await click('Mở bước luyện')
  const sheet = page.getByRole('dialog')
  await expect(sheet).toContainText('Ghi rõ phí của từng đơn')
  await click('Bắt đầu')
  await expect(sheet.getByText('Đang làm', { exact: true })).toBeVisible()
  await click('Tạm dừng')
  // The pause button and paused badge share a label. Wait for the refreshed step before reloading.
  const resume = sheet.getByRole('button', { name: 'Tiếp tục', exact: true })
  await expect(resume).toBeEnabled()
  await expect(sheet.getByText('Tạm dừng', { exact: true })).toBeVisible()
  await page.reload()
  await click('Tiếp tục luyện')
  await resume.click()
  await sheet.getByRole('link', { name: 'Hoàn thành' }).click()
  await page.getByLabel('Kết quả của bạn').fill('Đã thử cả hai phía của ngưỡng.')
  await page.getByRole('button', { name: 'Hoàn thành', exact: true }).click()
  const finished = page.getByRole('article')
  await expect(finished).toContainText('Đã ghi kết quả')
  await expect(finished).toContainText('Đã thử cả hai phía của ngưỡng.')
  expect(await finished.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
  await page.goto('/today?goalId=g2')
  await expect(page.getByText('Không còn bước đang chờ')).toBeVisible()
  await page.reload()
  await expect(page.getByText('Không còn bước đang chờ')).toBeVisible()
  expect(inference).toEqual([])
})

test('create the first step from Today, pause the goal and resume it from its plan', async ({
  page,
}) => {
  await page.setViewportSize({ width: 390, height: 856 })
  await page.goto('/today?goalId=g2')
  await page.getByRole('button', { name: 'Thêm bước', exact: true }).click()
  const dialog = page.getByRole('dialog', { name: 'Thêm bước' })
  await dialog.getByLabel('Việc cần làm').fill('Xác định tài nguyên')
  await dialog.getByLabel('Kết quả mong đợi').fill('Viết một đường dẫn cho danh sách sản phẩm.')
  await dialog.getByLabel('Điều kiện hoàn thành').fill('Đường dẫn phù hợp với quy ước của dự án.')
  await dialog.getByRole('button', { name: 'Lưu bước' }).click()
  await expect(page).toHaveURL(/plan\?goalId=g2$/)
  await expect(page.getByRole('article')).toContainText('Xác định tài nguyên')
  await page.getByRole('button', { name: 'Tạm dừng mục tiêu' }).click()
  await page.getByRole('button', { name: 'Tiếp tục mục tiêu' }).click()
  await expect(page.getByRole('button', { name: 'Tạm dừng mục tiêu' })).toBeEnabled()
  await expect(page.getByRole('article')).toContainText('Xác định tài nguyên')
})
