import { expect, test } from '@playwright/test'
import { selectEvidence } from './select-evidence'

const site = 'http://127.0.0.1:4180'
test('optional feedback can be changed and withdrawn without changing the plan', async ({
  page,
  request,
}) => {
  const url = `${site}/api/v1/goals/g1/actions`
  const before = await (await request.get(url)).json()
  await page.goto(`${site}/plan?goalId=g1`)
  await page.getByText(/Gợi ý mẫu/).click()
  await page.getByRole('button', { name: 'Hữu ích', exact: true }).click()
  await expect(page.getByText('Đã ghi nhận hữu ích.')).toBeVisible()
  await page.getByRole('button', { name: 'Không hữu ích' }).click()
  await expect(page.getByText('Đã ghi nhận không hữu ích.')).toBeVisible()
  await page.getByRole('button', { name: 'Rút phản hồi' }).click()
  await expect(page.getByText('Đã rút phản hồi.')).toBeVisible()
  expect(await (await request.get(url)).json()).toEqual(before)
})
test('search across pages without accents and keep the right goal on reload', async ({
  page,
  request,
}) => {
  await request.post(`${mock}/config`, { headers, data: { dataset: 'large' } })
  await page.setViewportSize({ width: 320, height: 800 })
  await page.goto('/goals')
  await page.getByRole('searchbox').fill('muc tieu 62')
  await page.getByRole('button', { name: 'Mục tiêu 62', exact: true }).click()
  await expect(page).toHaveURL(/goalId=g62/)
  await page.reload()
  await page.locator('.goal-more summary').click()
  await expect(page.getByRole('link', { name: 'Xem kế hoạch' })).toHaveAttribute(
    'href',
    '/plan?goalId=g62',
  )
})
test('compare direct assessments and select a gap without mapping', async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 820 })
  await page.goto(`${site}/evidence?goalId=g1`)
  await selectEvidence(page)
  await page.getByLabel('Đánh giá trực tiếp').check()
  await page.getByRole('button', { name: 'Xem phạm vi' }).click()
  await page.getByRole('button', { name: 'Xác nhận gửi AI để đánh giá' }).click()
  await expect(page).toHaveURL(/assessments\?.*assessmentId=/, { timeout: 15000 })
  await page.getByRole('button', { name: 'Xem chi tiết và phản biện' }).click()
  const pick = page.getByRole('combobox', { name: 'So sánh với lần đánh giá khác' })
  await pick.selectOption({ index: 1 })
  await expect(page.getByText(/Cùng phạm vi và phương pháp/)).toBeVisible()
  await page.keyboard.press('Escape')
  await page.getByRole('button', { name: /^R3/ }).click()
  await expect(page.getByRole('button', { name: 'Chọn làm ưu tiên', exact: true })).toBeVisible()
  expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(390)
})
test('only operators can draft, review, publish and retire an exact catalog version', async ({
  page,
  request,
}) => {
  await page.goto(`${site}/catalog`)
  await expect(page.getByRole('alert')).toContainText('không có quyền')
  const denied = await request.post(`${site}/api/v1/catalog/criteria`, { data: {} })
  expect(denied.status()).toBe(403)
  await request.post(`${mock}/config`, { headers, data: { role: 'operator' } })
  await page.reload()
  const button = (name: string) => page.getByRole('button', { name, exact: true })
  await button('Tạo phiên bản mới').first().click()
  await page.getByLabel('Nhãn phiên bản').fill('88.5')
  await button('Lưu bản nháp').click()
  const approve = async () => {
    await page.getByLabel('Vai trò người rà soát').fill('Rà soát nội bộ')
    await page.getByLabel('Nhận xét').fill('Đã kiểm tra.')
    await page.getByLabel('Kết luận').selectOption('approved')
    await button('Lưu rà soát').click()
    await expect(button('Công bố phiên bản')).toBeVisible()
  }
  await approve()
  await button('Sửa bản nháp').click()
  await page.getByLabel('Tên tiêu chí', { exact: true }).fill('Phiên bản kiểm thử')
  await button('Lưu bản nháp').click()
  await expect(page.getByLabel('Nhận xét')).toBeVisible()
  await expect(button('Công bố phiên bản')).toHaveCount(0)
  await approve()
  await button('Công bố phiên bản').click()
  await button('Ngừng cho chọn mới').click()
  await button('Xác nhận ngừng').click()
  await expect(page.getByRole('heading', { name: /Đã ngừng cho chọn mới/ })).toBeVisible()
  await button('Về danh sách').click()
  await button('Tạo tiêu chí chung').click()
  await page.getByLabel('Mã tiêu chí').fill('TST-88')
  await page.getByLabel('Nhãn phiên bản').fill('1')
  await page.getByLabel('Tên tiêu chí', { exact: true }).fill('Bản chưa đủ')
  await button('Lưu bản nháp').click()
  await approve()
  await button('Công bố phiên bản').click()
  await expect(page.getByRole('alert')).toContainText('chưa hợp lệ')
})
const mock = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${mock}/reset`, { headers })).ok()).toBe(true)
})
test('week selection follows local dates and only prepares a reminder', async ({ page }) => {
  await page.setViewportSize({ width: 1280, height: 720 })
  await page.clock.setFixedTime(new Date(2026, 11, 31, 10))
  const writes: string[] = []
  page.on('request', (request) => {
    if (request.method() === 'PUT' && request.url().includes('/reminders'))
      writes.push(request.url())
  })
  await page.route('**/checkpoints?**', async (route) => {
    const d = new Date(2026, 11, 31, 20)
    const params = new URL(route.request().url()).searchParams
    const inWeek = new Date(params.get('from') ?? '') <= d && d < new Date(params.get('to') ?? '')
    await route.fulfill({
      json: {
        items: inWeek
          ? [
              {
                reminderId: 'r1',
                goalId: 'g1',
                scheduleVersion: 1,
                dueAt: d.toISOString(),
                timezone: 'Asia/Ho_Chi_Minh',
                state: 'upcoming',
              },
            ]
          : [],
        nextCursor: null,
      },
    })
  })
  await page.goto(`${site}/goals?goalId=g1`)
  const week = page.getByRole('region', { name: 'Tuần này' })
  const today = week.locator('time[aria-current="date"]')
  await expect(today).toHaveAttribute('datetime', '2026-12-31')
  await expect(today.locator('i')).toHaveCount(1)
  await expect(week.getByRole('link', { name: /20:00/ })).toHaveAttribute('href', '/plan?goalId=g1')
  await week.getByRole('button', { name: 'Tuần sau' }).click()
  await expect(week.locator('time').first()).toHaveAttribute('datetime', '2027-01-04')
  await week.getByRole('button', { name: 'Tuần trước' }).click()
  await week.getByRole('radio', { checked: true }).press('ArrowRight')
  await expect(week.getByRole('radio', { checked: true })).toHaveAccessibleName(/01\/01\/2027/)
  await week.getByRole('link', { name: /Đặt lịch/ }).click()
  await expect(page.locator('#due')).toHaveValue(/^2027-01-01T/)
  expect(writes).toEqual([])
})

test.describe('weekly reminder presets', () => {
  test.use({ timezoneId: 'UTC' })

  test('a different saved zone cannot move the marker to the previous day', async ({ page }) => {
    await page.setViewportSize({ width: 1280, height: 840 })
    await page.clock.setFixedTime(new Date('2098-12-31T10:00:00Z'))
    await page.goto(`${site}/schedule?goalId=g1`)
    const time = page.locator('#due')
    const zone = page.locator('#zone')
    const save = page.getByRole('button', { name: 'Lưu lịch', exact: true })
    await time.fill('2099-01-07T00:30')
    await zone.fill('Asia/Ho_Chi_Minh')
    await save.click()
    await expect(page.getByText('Đã lưu lịch.')).toBeVisible()
    await page.reload()
    await expect(zone).toHaveValue('Asia/Ho_Chi_Minh')
    await expect(time).toHaveValue('2099-01-07T00:30')

    const week = page.getByRole('region', { name: 'Tuần này' })
    const selected = week.locator('time[datetime="2099-01-01"]')
    await selected.click()
    await week.getByRole('link', { name: /Đặt lịch/ }).click()
    await expect(time).toHaveValue('2099-01-01T00:30')
    await expect(zone).toHaveValue('UTC')
    await save.click()
    await expect(page.getByText('Đã lưu lịch.')).toBeVisible()
    await page.reload()
    await expect(time).toHaveValue('2099-01-01T00:30')
    await expect(selected.locator('i')).toHaveCount(1)
    await expect(week.locator('time[datetime="2098-12-31"] i')).toHaveCount(0)
  })
})

test('schedule validates zones, guards stale writes and requires explicit email confirmation', async ({
  page,
  request,
}) => {
  await page.setViewportSize({ width: 390, height: 840 })
  await page.goto(`${site}/plan?goalId=g1`)
  await page.getByRole('button', { name: 'Thêm', exact: true }).press('Enter')
  await page.getByRole('link', { name: 'Lịch rà soát' }).click()
  const button = (name: string) => page.getByRole('button', { name, exact: true })
  const email = page.getByLabel('Nhắc thêm qua email')
  await expect(email).not.toBeChecked()
  await button('Chọn giờ này ngày mai').click()
  await page.getByLabel('Múi giờ').fill('Nowhere/Invalid')
  await button('Lưu lịch').click()
  await expect(page.getByRole('alert')).toContainText('múi giờ')
  await page.getByLabel('Múi giờ').fill('Asia/Bangkok')
  await email.check()
  await button('Lưu lịch').click()
  await button('Xác nhận gửi email').click()
  await expect(page.getByText('Đã lưu lịch.')).toBeVisible()
  await expect(page.getByText(/Sắp tới/)).toBeVisible()
  await page.reload()
  await expect(email).toBeChecked()
  await request.post(`${mock}/config`, { headers, data: { failure: '412' } })
  await button('Tạm dừng nhắc').click()
  await button('Tải lại lịch').click()
  await button('Tạm dừng nhắc').click()
  await expect(page.getByText(/Đã ngừng gửi/)).toBeVisible()
  await expect(page.getByText(/Sắp tới/)).toHaveCount(0)
  await button('Gỡ lịch').click()
  await expect(page.getByText('Đã gỡ lịch.')).toBeVisible()
  expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(390)
})
test('export and preview a goal, cancel, handle stale scope and delete only after confirmation', async ({
  page,
  request,
}) => {
  await page.setViewportSize({ width: 320, height: 800 })
  await page.goto(`${site}/goals?goalId=g1`)
  await page.locator('.goal-more summary').click()
  await expect(page.getByRole('link', { name: 'Xem kế hoạch' })).toBeVisible()
  await page.getByRole('button', { name: /Tài khoản/ }).click()
  await page.getByRole('link', { name: 'Dữ liệu cá nhân' }).click()
  await page.getByRole('radio', { name: /Mục tiêu “/ }).check()
  await page.getByRole('button', { name: 'Yêu cầu xuất dữ liệu' }).click()
  const ready = page.getByRole('button', { name: 'Tải tệp JSON' })
  await expect(ready).toBeVisible({ timeout: 12000 })
  const downloaded = page.waitForEvent('download')
  await ready.click()
  expect((await downloaded).suggestedFilename()).toMatch(/\.json$/)
  const preview = page.getByRole('button', { name: 'Xóa mục tiêu' })
  await preview.click()
  const confirm = page.getByRole('button', { name: 'Xác nhận xóa' })
  await expect(confirm).toBeDisabled()
  await page.getByRole('button', { name: 'Hủy' }).click()
  await preview.click()
  await page.getByRole('checkbox').check()
  await request.post(`${mock}/config`, { headers, data: { failure: '409' } })
  await confirm.click()
  await page.getByRole('button', { name: 'Xem lại phạm vi' }).click()
  await expect(confirm).toBeDisabled()
  await page.getByRole('checkbox').check()
  await confirm.click()
  await expect(page.getByText('Đã xóa dữ liệu.')).toBeVisible({ timeout: 12000 })
  expect((await request.get(`${site}/api/v1/goals/g1`)).status()).toBe(404)
  expect((await request.get(`${site}/api/v1/goals/g2`)).status()).toBe(200)
})
test('deletion receipt stays out of URLs and storage and replaces revoked credentials', async ({
  page,
}) => {
  await page.goto(`${site}/privacy`)
  const reply = page.waitForResponse((r) => r.url().endsWith('/deletion-previews'))
  await page.getByRole('button', { name: 'Xóa tài khoản và dữ liệu' }).click()
  const { statusReceipt } = await (await reply).json()
  await page.route('**/api/v1/deletion-requests/*', (route) => route.fulfill({ status: 503 }), {
    times: 1,
  })
  await page.getByRole('checkbox').check()
  const status = page.waitForRequest(
    (req) => req.method() === 'GET' && req.url().includes('/deletion-requests/'),
  )
  await page.getByRole('button', { name: 'Xác nhận xóa' }).click()
  expect((await status).headers().authorization).toBe(`Bearer ${statusReceipt}`)
  await page.getByRole('button', { name: 'Thử lại' }).click()
  await expect(page.getByText('Đã xóa dữ liệu.')).toBeVisible({ timeout: 12000 })
  expect(page.url()).not.toContain(statusReceipt)
  expect(await page.evaluate(() => localStorage.getItem('eterate.access'))).toBeNull()
  expect(await page.evaluate(() => JSON.stringify([localStorage, sessionStorage]))).not.toContain(
    statusReceipt,
  )
})
