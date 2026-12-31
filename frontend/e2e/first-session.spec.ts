import { expect, test } from '@playwright/test'
import fixture from '../../contracts/uc00-accounts/fixture.json' with { type: 'json' }

const mock = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
const goal = 'Viết ca kiểm thử cho giá trị biên'
const evidence = 'Đã thử 0, 1 và 5'
const task = 'Thêm ca kiểm thử với số 6'

for (const width of [390, 1280]) {
  const mobile = width < 768
  test.describe(`first session at ${width}px`, () => {
    test.use({
      storageState: { cookies: [], origins: [] },
      viewport: { width, height: 844 },
      isMobile: mobile,
      hasTouch: mobile,
    })
    test('follow the public example from an empty workspace to a saved plan', async ({
      page,
      request,
    }, info) => {
      expect((await request.post(`${mock}/reset`, { headers })).ok()).toBe(true)
      const setup = await request.post(`${mock}/config`, {
        headers,
        data: { dataset: 'empty', session: 'expired' },
      })
      expect(setup.ok()).toBe(true)
      const button = (name: string) => page.getByRole('button', { name, exact: true })
      const nav = page.getByRole('navigation', { name: mobile ? 'Điều hướng chính' : 'Không gian' })
      const review = async (name: string) => {
        expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
          width,
        )
        if (process.env.REVIEW_UI)
          await page.screenshot({ path: info.outputPath(`${name}.png`), fullPage: true })
      }
      await page.goto('/')
      if (mobile) await page.getByRole('link', { name: 'Xem ví dụ' }).tap()
      await page.getByRole('link', { name: 'Kế hoạch' }).click()
      await expect(page.getByText(task)).toBeVisible()
      await review('guide')
      await page.getByRole('link', { name: 'Đăng nhập' }).click()
      const { email, password } = fixture.scenarios.login.request.body
      await page.getByLabel('Email', { exact: true }).fill(email)
      await page.getByLabel('Mật khẩu', { exact: true }).fill(password)
      await button('Đăng nhập').click()
      await expect(page.getByText('Chưa có mục tiêu nào.')).toBeVisible()
      await review('empty')
      const writes: string[] = []
      page.on('request', (request) => {
        if (request.method() === 'POST' && request.url().endsWith('/goals'))
          writes.push(request.url())
      })
      await button('Thêm mục tiêu').click()
      await page.getByLabel(/Tên mục tiêu/).fill(goal)
      await page.getByRole('button', { name: 'Chọn tiêu chí', exact: true }).click()
      await page.getByLabel(/Số phút mỗi lần/).fill('15')
      expect(writes).toHaveLength(0)
      await button('Lưu mục tiêu').click()
      await expect(page.getByRole('heading', { name: goal })).toBeVisible()
      expect(writes).toHaveLength(1)
      await review('goal')
      await page.locator('.goal-more summary').click()
      await page.getByRole('link', { name: 'Xem bộ tiêu chí' }).click()
      await page.getByLabel('Tìm tiêu chí').fill('Kiểm thử')
      await page.getByRole('button', { name: /phiên bản 0.2/ }).click()
      await button('Gắn vào mục tiêu').click()
      await button('Gắn tiêu chí').click()
      await expect(page.getByText(/Đã gắn vào mục tiêu/)).toBeVisible()
      await review('criteria')
      await nav.getByRole('link', { name: 'Minh chứng' }).click()
      await button('Thêm minh chứng').click()
      await page.getByLabel('Tên minh chứng').fill(evidence)
      await page.getByLabel('Nội dung').fill('Hàm từ chối 0 và nhận 1, 5. Chưa kiểm tra 6.')
      await button('Lưu minh chứng').click()
      await expect(page.getByRole('heading', { name: evidence })).toBeVisible()
      await button('Về danh sách').click()
      await review('evidence')
      await nav.getByRole('link', { name: 'Kế hoạch' }).click()
      await button('Thêm bước').click()
      await page.getByLabel('Việc cần làm').fill(task)
      await page.getByLabel('Kết quả mong đợi').fill('Hàm từ chối 6')
      await page.getByLabel('Điều kiện hoàn thành').fill('Chạy thành công cả bốn ca')
      await page.getByLabel(/Số phút dự kiến/).fill('15')
      await button('Lưu bước').click()
      await expect(page.getByRole('article')).toContainText(task)
      await page.reload()
      await expect(page.getByRole('article')).toContainText(task)
      await review('plan')
      await nav.getByRole('link', { name: 'Hôm nay', exact: true }).click()
      await expect(page.getByRole('heading', { name: task })).toBeVisible()
      await expect(page.getByText('15 phút')).toBeVisible()
      await expect(page.getByText('Chạy thành công cả bốn ca')).toBeVisible()
      await review('today')
      await page.getByRole('button', { name: /^Tài khoản/ }).click()
      await button('Đăng xuất').click()
      await expect(button('Đăng nhập')).toBeVisible()
    })
  })
}
