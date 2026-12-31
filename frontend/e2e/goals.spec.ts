import AxeBuilder from '@axe-core/playwright'
import { expect, test } from '@playwright/test'
import fixture from '../../contracts/uc01-goals/fixture.json' with { type: 'json' }

const { scenarios, setup } = fixture

const mock = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${mock}/reset`, { headers })).ok()).toBe(true)
})
test('empty goals have readable instructions and a guide at phone and desktop widths', async ({
  page,
  request,
}) => {
  await request.post(`${mock}/config`, { headers, data: { dataset: 'empty' } })
  await page.goto('/goals')
  const empty = page.locator('.goal-empty')
  await expect(empty.getByRole('heading')).toBeVisible()
  await expect(empty.getByRole('link')).toHaveAttribute('href', '/guide')
  for (const width of [320, 390, 1280]) {
    await page.setViewportSize({ width, height: 800 })
    const result = await new AxeBuilder({ page })
      .include('.goal-empty')
      .withRules(['color-contrast'])
      .analyze()
    expect(result.violations).toEqual([])
    expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
      width,
    )
  }
})

test('workspace shortcuts stay reachable on a long goal list', async ({ page, request }) => {
  await request.post(`${mock}/config`, { headers, data: { dataset: 'large' } })
  await page.setViewportSize({ width: 1280, height: 440 })
  await page.goto('/goals')
  const sidebar = page.getByRole('complementary')
  const week = sidebar.getByRole('region', { name: 'Tuần này' })
  await expect(week.locator('time[aria-current="date"]')).toHaveCount(1)
  await expect(page.locator('link[rel="icon"]')).toHaveAttribute('href', '/eterate.svg')
  const scroll = sidebar.locator('.sidebar-scroll')
  await expect
    .poll(() => scroll.evaluate((el) => el.scrollHeight - el.clientHeight))
    .toBeGreaterThan(0)
  await expect(sidebar.getByRole('button', { name: 'Cài đặt' })).toBeInViewport()
  await scroll.evaluate((el) => el.scrollTo(0, el.scrollHeight))
  await expect(week).toBeInViewport()
  await expect(scroll).toHaveCSS('scrollbar-gutter', 'stable')
  await expect(page).toHaveURL(/\/goals/)
  await page.keyboard.press('Control+k')
  const search = page.getByRole('dialog')
  const field = search.getByRole('searchbox')
  await expect(field).toBeFocused()
  await field.fill('REST')
  await expect(search.getByRole('button', { name: 'Thiết kế REST API' })).toBeVisible()
  await field.press('Enter')
  await expect(page).toHaveURL(/goalId=/)
  await expect(page.getByRole('heading', { name: 'Thiết kế REST API' })).toBeVisible()
  await page.evaluate(() => window.scrollTo(0, 300))
  await expect.poll(() => page.evaluate(() => window.scrollY)).toBeGreaterThan(0)
  for (const element of [sidebar, page.getByRole('banner')]) {
    await expect.poll(async () => (await element.boundingBox())?.y).toBe(0)
  }
  await sidebar.getByRole('button', { name: 'Cài đặt' }).click()
  await expect(page.getByRole('dialog', { name: 'Tài khoản' })).toBeVisible()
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
for (const width of [320, 1280])
  test(`return from a plan keeps the goal beyond page one at ${width}`, async ({
    page,
    request,
  }) => {
    await request.post(`${mock}/config`, { headers, data: { dataset: 'large' } })
    await page.setViewportSize({ width, height: 856 })
    await page.goto('/goals')
    await page.getByRole('button', { name: 'Tiếp theo' }).click()
    await expect(page.getByRole('button', { name: 'Trang đầu' })).toBeVisible()
    const details = page.getByRole('region', { name: 'Chi tiết mục tiêu' })
    const plan = details.getByRole('link', { name: 'Xem kế hoạch' })
    const href = '/plan?goalId=g6'
    await page.locator('.goal-more summary').click()
    await expect(plan).toHaveAttribute('href', href)
    const title = await details.getByRole('heading', { level: 2 }).innerText()
    await plan.click()
    const nav = page.getByRole('navigation', {
      name: width < 768 ? 'Điều hướng chính' : 'Không gian',
    })
    if (width < 768) await nav.getByRole('button', { name: 'Thêm' }).click()
    const back = (width < 768 ? page.getByRole('dialog') : nav).getByRole('link', {
      name: 'Mục tiêu',
    })
    await expect(back).toHaveAttribute('href', '/goals?goalId=g6')
    await back.click()
    await page.locator('.goal-more summary').click()
    await expect(plan).toHaveAttribute('href', href)
    await expect(details.getByRole('heading', { level: 2 })).toHaveText(title)
    await page
      .locator('#goal-choices')
      .getByRole('button', { name: /Kiểm thử phần mềm/ })
      .click()
    await expect(page).toHaveURL(/goalId=g1/)
    await page.reload()
    await page.locator('.goal-more summary').click()
    await expect(plan).toHaveAttribute('href', '/plan?goalId=g1')
    await page.goBack()
    await page.locator('.goal-more summary').click()
    await expect(plan).toHaveAttribute('href', href)
  })

test('unavailable goal never opens a different goal', async ({ page }) => {
  await page.goto('/goals?goalId=missing')
  await expect(page.getByRole('alert')).toContainText('Không tìm thấy mục tiêu')
  await expect(page.getByRole('button', { name: 'Chỉnh mục tiêu' })).toHaveCount(0)
  await expect(page.getByRole('link', { name: 'Kế hoạch', exact: true })).toHaveAttribute(
    'href',
    '/plan',
  )
  await page
    .locator('#goal-choices')
    .getByRole('button', { name: /Kiểm thử phần mềm/ })
    .click()
  await page.locator('.goal-more summary').click()
  await expect(page.getByRole('link', { name: 'Xem kế hoạch' })).toHaveAttribute(
    'href',
    '/plan?goalId=g1',
  )
})

for (const width of [320, 390, 1280])
  test(`reflow ${width}`, async ({ page }) => {
    await page.setViewportSize({ width, height: 856 })
    await page.goto('/goals')
    await expect(page.getByRole('button', { name: /Thiết kế REST/ })).toBeVisible()
    await expect(page.getByRole('button', { name: 'Tạm dừng', exact: true })).toBeVisible()
    await page.getByRole('combobox').focus()
    await page.keyboard.press('Tab')
    await expect(page.getByRole('button', { name: 'Thêm mục tiêu' })).toBeFocused()
    await page.keyboard.press('Tab')
    await expect(
      page.locator('#goal-choices').getByRole('button', { name: /Kiểm thử phần mềm/ }),
    ).toBeFocused()
    expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(
      width,
    )
    const violations = (await new AxeBuilder({ page }).analyze()).violations
    expect(
      violations
        .filter((v) => ['critical', 'serious'].includes(v.impact ?? ''))
        .map(({ id, nodes }) => ({ id, targets: nodes.map((node) => node.target) })),
    ).toEqual([])
    await page.getByRole('button', { name: 'Thêm mục tiêu' }).click()
    const dialog = page.getByRole('dialog')
    const title = dialog.getByLabel(/Tên mục tiêu/)
    await expect(title).toBeFocused()
    await page.keyboard.press('Enter')
    await expect(title).toHaveAccessibleDescription('Nhập tên mục tiêu.')
    await expect(title).toBeFocused()
    expect(await dialog.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
    const formScan = await new AxeBuilder({ page }).include('[role="dialog"]').analyze()
    expect(
      formScan.violations
        .filter((v) => ['critical', 'serious'].includes(v.impact ?? ''))
        .map((v) => v.id),
    ).toEqual([])
    await page.keyboard.press('Escape')
    await expect(page.getByRole('button', { name: 'Thêm mục tiêu' })).toBeFocused()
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

test('UC01 validates transition headers, payload, state and owner before writing', async ({
  request,
}) => {
  const { path, body, headers: valid } = scenarios.pause.request
  const post = (data: object, headers: Record<string, string>) =>
    request.post(path, { data, headers })
  expect((await post(body, {})).status()).toBe(400)
  expect((await post(body, { ...valid, 'If-Match': '"bad tag"' })).status()).toBe(400)
  expect((await post({ ...body, extra: true }, valid)).status()).toBe(400)
  expect((await post(body, { ...valid, 'Content-Type': 'text/plain' })).status()).toBe(415)
  const invalid = await post({ event: 'resume' }, valid)
  expect(invalid.status()).toBe(409)
  expect(await invalid.json()).toMatchObject({ code: 'invalid_transition' })
  const accepted = await post(body, valid)
  expect(accepted.status()).toBe(200)
  expect(accepted.headers().etag).toBe(scenarios.pause.response.headers.ETag)
  expect(await accepted.json()).toMatchObject({
    state: 'paused',
    revisionId: setup.goal.revisionId,
    criteria: setup.goal.criteria,
  })
  const stale = await post(body, valid)
  expect(stale.status()).toBe(412)
  expect(await stale.json()).toMatchObject({ code: 'stale_revision' })
  await request.post(`${mock}/config`, { headers, data: { session: 'other' } })
  expect((await post(body, valid)).status()).toBe(404)
  await request.post(`${mock}/config`, { headers, data: { session: 'expired' } })
  expect((await post(body, valid)).status()).toBe(401)
})

test('keyboard transitions persist and refresh filtered lists', async ({ page }) => {
  await page.goto('/goals')
  const button = (name: string) => page.getByRole('button', { name, exact: true })
  await button('Tạm dừng').focus()
  await page.keyboard.press('Enter')
  await expect(button('Tiếp tục')).toBeEnabled()
  await page.reload()
  await expect(button('Tiếp tục')).toBeEnabled()
  await page.getByRole('combobox').selectOption('paused')
  await expect(page).toHaveURL(/state=paused/)
  await page.locator('.goal-more summary').click()
  await button('Đóng mục tiêu').click()
  await expect(
    page.locator('#goal-choices').getByRole('button', { name: /Kiểm thử phần mềm/ }),
  ).toHaveCount(0)
  await page.getByRole('combobox').selectOption('closed')
  await button('Mở lại').click()
  await expect(
    page.locator('#goal-choices').getByRole('button', { name: /Kiểm thử phần mềm/ }),
  ).toHaveCount(0)
  await page.getByRole('combobox').selectOption('active')
  await expect(button('Tạm dừng')).toBeVisible()
  await page.locator('.goal-more summary').click()
  await expect(page.getByText(/phiên bản 0.1/)).toBeVisible()
})

test('UC01 replays normalized create requests and rejects incompatible writes', async ({
  request,
}) => {
  const { path, headers, body } = scenarios.create.request
  const post = (data: object, requestHeaders: Record<string, string>) =>
    request.post(path, { headers: requestHeaders, data })
  expect((await post(body, {})).status()).toBe(400)
  expect((await post(body, { ...headers, 'Idempotency-Key': 'x'.repeat(129) })).status()).toBe(400)
  expect((await post(body, { ...headers, 'Content-Type': 'text/plain' })).status()).toBe(415)
  expect((await post({ ...body, title: '  ' }, headers)).status()).toBe(422)
  expect(
    (await post({ ...body, criteria: [...body.criteria, ...body.criteria] }, headers)).status(),
  ).toBe(422)
  const first = await post(body, headers)
  expect(first.status()).toBe(201)
  const created = await first.json()
  expect(created).toMatchObject({ revisionNo: 1, state: 'active', title: body.title })
  expect(first.headers().location).toBe(`${path}/${created.id}`)
  const { criteria, ...rest } = scenarios.createReplay.request.body
  const replay = await post({ criteria, ...rest, title: `  ${body.title} ` }, headers)
  expect(replay.status()).toBe(201)
  expect(await replay.json()).toEqual(created)
  expect(replay.headers().etag).toBe(first.headers().etag)
  expect((await post({ ...body, title: 'New intent' }, headers)).status()).toBe(409)
  expect((await (await request.get(path)).json()).items).toHaveLength(6)
})

test('a lost create response can be retried once without duplicating the goal', async ({
  page,
  request,
}) => {
  await page.goto('/goals?state=paused')
  await page.getByRole('button', { name: 'Thêm mục tiêu' }).click()
  const title = page.getByLabel(/Tên mục tiêu/)
  const name = 'Rà soát API'
  await title.fill(name)
  await page.getByRole('button', { name: 'Chọn tiêu chí', exact: true }).click()
  const keys: string[] = []
  await page.route('**/api/v1/goals', async (route) => {
    if (route.request().method() !== 'POST') return route.continue()
    keys.push(route.request().headers()['idempotency-key'] ?? '')
    if (keys.length > 1) return route.continue()
    const accepted = await route.fetch()
    expect(accepted.status()).toBe(201)
    await route.abort('failed')
  })
  const save = page.getByRole('button', { name: 'Lưu mục tiêu' })
  await save.click()
  await expect(page.getByRole('alert')).toContainText('Chưa xác nhận')
  await expect(title).toHaveValue(name)
  await save.click()
  await expect(page.getByRole('heading', { name })).toBeVisible()
  await expect(page.getByRole('combobox')).toHaveValue('')
  expect(keys).toHaveLength(2)
  expect(keys[0]).toBeTruthy()
  expect(keys[0]).toBe(keys[1])
  expect((await (await request.get('/api/v1/goals')).json()).items).toHaveLength(6)
  await page.reload()
  await expect(page.getByRole('heading', { name })).toBeVisible()
})

test('two tabs compare stale revisions before saving only the edited fields', async ({
  page,
  context,
  request,
}) => {
  await page.setViewportSize({ width: 320, height: 720 })
  const other = await context.newPage()
  await Promise.all([page.goto('/goals'), other.goto('/goals')])
  for (const tab of [page, other]) {
    await tab.getByRole('button', { name: 'Chỉnh mục tiêu' }).click()
    await expect(tab.getByLabel(/Tên mục tiêu/)).toBeFocused()
    await tab.getByRole('button', { name: 'Chọn tiêu chí', exact: true }).click()
  }
  const save = page.getByRole('button', { name: 'Lưu thay đổi' })
  await expect(save).toBeDisabled()
  await page.getByLabel(/Tên mục tiêu/).fill('Tên tôi sửa')
  await other.getByLabel(/Tên mục tiêu/).fill('Tên từ tab khác')
  await other.getByLabel(/Số phút/).fill('30')
  const path = scenarios.updateAvailability.request.path
  const remote = other.waitForResponse((r) => r.request().method() === 'PATCH')
  await other.getByRole('button', { name: 'Lưu thay đổi' }).click()
  const updated = await remote
  expect(updated.status()).toBe(200)
  const stale = page.waitForResponse((r) => r.request().method() === 'PATCH')
  await save.click()
  const rejected = await stale
  expect(rejected.status()).toBe(412)
  expect(rejected.request().headers()['if-match']).toBe(setup.etag)
  const dialog = page.getByRole('dialog')
  await expect(dialog.getByText('Tên từ tab khác')).toBeVisible()
  await expect(dialog.getByLabel(/Tên mục tiêu/)).toHaveValue('Tên tôi sửa')
  await expect(save).toBeDisabled()
  expect(await dialog.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
  const scan = await new AxeBuilder({ page }).include('[role="dialog"]').analyze()
  expect(
    scan.violations
      .filter((v) => ['critical', 'serious'].includes(v.impact ?? ''))
      .map((v) => v.id),
  ).toEqual([])
  await dialog.getByRole('button', { name: 'Giữ phần tôi đã sửa' }).click()
  await expect(dialog.getByLabel(/Số phút/)).toHaveValue('30')
  expect((await (await request.get(path)).json()).revisionNo).toBe(4)
  const response = page.waitForResponse((r) => r.request().method() === 'PATCH')
  await save.click()
  const accepted = await response
  expect(accepted.status()).toBe(200)
  expect(accepted.request().headers()['if-match']).toBe(updated.headers().etag)
  expect(accepted.request().postDataJSON()).toEqual({ title: 'Tên tôi sửa' })
  await page.locator('.goal-more summary').click()
  await expect(page.getByText('Bản sửa đổi 5')).toBeVisible()
  await page.reload()
  await expect(page.getByRole('heading', { name: 'Tên tôi sửa' })).toBeVisible()
  await expect(page.getByText('30 phút')).toBeVisible()
  await page.locator('.goal-more summary').click()
  await expect(page.getByText(/phiên bản 0.1/)).toBeVisible()
})

test('UC01 patch rejects stale or invalid writes without advancing the revision', async ({
  request,
}) => {
  const { path, body, headers } = scenarios.updateAvailability.request
  expect((await request.patch(path, { data: body })).status()).toBe(400)
  expect(
    (
      await request.patch(path, {
        data: body,
        headers: { ...headers, 'Content-Type': 'text/plain' },
      })
    ).status(),
  ).toBe(415)
  expect((await request.patch(path, { data: {}, headers })).status()).toBe(422)
  const updated = await request.patch(path, { data: body, headers })
  expect(updated.status()).toBe(200)
  expect(updated.headers().etag).toBe(scenarios.updateAvailability.response.headers.ETag)
  const goal = await updated.json()
  expect(goal).toMatchObject({
    revisionNo: 4,
    minutesPerSession: 10,
    criteria: setup.goal.criteria,
  })
  const rejected = await request.patch(path, { data: { title: 'Stale' }, headers })
  expect(rejected.status()).toBe(412)
  expect(await rejected.json()).toMatchObject({ code: 'stale_revision' })
  expect(await (await request.get(path)).json()).toEqual(goal)
})

test('shared catalog and private version reads enforce pagination, ownership and unique pins', async ({
  request,
}) => {
  const path = '/api/v1/catalog/criteria'
  const privatePath = '/api/v1/personal-criteria/pc1/versions'
  const first = await (await request.get(`${path}?limit=1`)).json()
  expect(
    first.items.map((item: { criterionVersionId: string }) => item.criterionVersionId),
  ).toEqual(['cv2'])
  const second = await (
    await request.get(path, { params: { cursor: first.nextCursor, limit: 1 } })
  ).json()
  expect(second.items[0].criterionVersionId).toBe('cv1')
  expect(second.nextCursor).toBeNull()
  expect((await request.get(`${path}?limit=0`)).status()).toBe(400)
  const versions = await (await request.get(privatePath)).json()
  expect(versions.items.map((item: { versionId: string }) => item.versionId)).toEqual([
    'pcv2',
    'pcv1',
  ])
  const { path: goalPath, body, headers: goalHeaders } = scenarios.create.request
  const post = (ids: string[]) =>
    request.post(goalPath, {
      headers: goalHeaders,
      data: {
        ...body,
        criteria: ids.map((criterionVersionId) => ({ criterionVersionId, role: 'target' })),
      },
    })
  expect((await post(['cv1', 'cv2'])).status()).toBe(422)
  expect((await post(['pcv1', 'pcv2'])).status()).toBe(422)
  expect((await post(['unknown'])).status()).toBe(404)
  const retired = await post([setup.retiredCriterionVersionId])
  expect(retired.status()).toBe(409)
  expect(await retired.json()).toMatchObject({ code: 'criterion_retired' })
  await request.post(`${mock}/config`, { headers, data: { session: 'other' } })
  expect((await request.get(path)).status()).toBe(200)
  expect((await request.get(privatePath)).status()).toBe(404)
  await request.post(`${mock}/config`, { headers, data: { session: 'expired' } })
  expect((await request.get(path)).status()).toBe(401)
  expect((await request.get(privatePath)).status()).toBe(401)
})

test('selects catalog and personal versions from a viewed goal and keeps pins across reload', async ({
  page,
}) => {
  await page.setViewportSize({ width: 320, height: 800 })
  await page.goto('http://127.0.0.1:4180/goals')
  await page.getByRole('button', { name: /Tối ưu truy vấn/ }).click()
  await page.locator('.goal-more summary').click()
  await expect(page.getByText(/cá nhân, phiên bản 1/)).toBeVisible()
  await page.getByRole('button', { name: 'Thêm mục tiêu' }).click()
  const dialog = page.getByRole('dialog')
  const button = (name: string | RegExp) => dialog.getByRole('button', { name })
  await dialog.getByLabel(/Tên mục tiêu/).fill('Thử API')
  await page.getByRole('button', { name: 'Chọn tiêu chí', exact: true }).click()
  await button('Bộ tiêu chí chung').click()
  await dialog.getByText('Xem điều kiện và nguồn').first().click()
  await expect(dialog.getByRole('link', { name: 'pytest: parametrize' }).first()).toBeVisible()
  await button(/^Chọn .* phiên bản 0.2$/).focus()
  await page.keyboard.press('Enter')
  await dialog.getByRole('combobox').selectOption('exploration')
  await button('Cá nhân').click()
  await dialog.getByText('Xem điều kiện và nguồn').first().click()
  await expect(dialog.getByText(/Do bạn tự đặt/).first()).toBeVisible()
  await button(/^Chọn .* phiên bản 2$/).click()
  expect(await dialog.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
  const scan = await new AxeBuilder({ page }).include('[role="dialog"]').analyze()
  expect(
    scan.violations
      .filter((v) => ['critical', 'serious'].includes(v.impact ?? ''))
      .map((v) => v.id),
  ).toEqual([])
  const create = page.waitForRequest(
    (req) => req.method() === 'POST' && req.url().endsWith('/goals'),
  )
  await button('Lưu mục tiêu').click()
  expect((await create).postDataJSON().criteria).toEqual([
    { criterionVersionId: 'cv2', role: 'exploration' },
    { criterionVersionId: 'pcv2', role: 'target' },
  ])
  await expect(page.getByRole('heading', { name: 'Thử API' })).toBeVisible()
  await page.reload()
  await page.getByRole('button', { name: 'Chỉnh mục tiêu' }).click()
  await page.getByRole('button', { name: 'Chọn tiêu chí', exact: true }).click()
  await button('Cá nhân').click()
  await dialog.getByLabel('ID tiêu chí cá nhân').fill('pc1')
  await button('Tra cứu phiên bản').click()
  await expect(button(/^Đã chọn .* phiên bản 2$/)).toBeDisabled()
  await button(/^Đổi phiên bản .* phiên bản 1$/).click()
  await expect(button(/^Đã chọn .* phiên bản 1$/)).toBeDisabled()
  await button(/^Đổi phiên bản .* phiên bản 2$/).click()
  await dialog.getByLabel(/Tên mục tiêu/).fill('Thử API mở rộng')
  await button('Lưu thay đổi').click()
  await expect(page.getByRole('heading', { name: 'Thử API mở rộng' })).toBeVisible()
  await page.locator('.goal-more summary').click()
  await expect(page.getByText(/Tiêu chí chính, cá nhân, phiên bản 2/)).toBeVisible()
  await expect(page.getByText(/Khám phá, bộ chung, phiên bản 0.2/)).toBeVisible()
})
