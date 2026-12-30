import AxeBuilder from '@axe-core/playwright'
import { expect, type Page, test } from '@playwright/test'
import { selectEvidence } from './select-evidence'

const control = 'http://127.0.0.1:4100/__mock'
const headers = { 'X-Mock-Control': '1' }
test.use({ baseURL: 'http://127.0.0.1:4180' })
test.beforeEach(async ({ request }) => {
  expect((await request.post(`${control}/reset`, { headers })).ok()).toBeTruthy()
})
const actions = '/api/v1/goals/g1/actions'
const generate = (page: Page) => page.getByRole('button', { name: 'Đề xuất bước tiếp theo' })
const manual = (page: Page) => page.getByRole('button', { name: 'Tự thêm bước' })
const edit = (page: Page) => page.getByRole('button', { name: 'Chỉnh bước' })

async function openGap(page: Page) {
  await page.getByRole('button', { name: /^R3/ }).click()
  await page.getByRole('button', { name: 'Chọn làm ưu tiên' }).click()
}

async function priority(page: Page, mapped = false) {
  await page.goto('/evidence?goalId=g1')
  await selectEvidence(page)
  if (!mapped) await page.getByLabel('Đánh giá trực tiếp').check()
  await page.getByRole('button', { name: 'Xem phạm vi' }).click()
  if (mapped) {
    await page.getByText('Xác nhận gửi AI để đối chiếu').click()
    const card = page.getByRole('article').first()
    await card.getByText('Xác nhận liên kết', { exact: true }).click()
    await card.getByText('Lưu quyết định').click()
    await expect(card).toContainText('Quyết định của bạn: Xác nhận')
  }
  await page.getByText('Xác nhận gửi AI để đánh giá').click()
  await expect(page).toHaveURL(/assessments\?.*assessmentId=/, { timeout: 15000 })
  await openGap(page)
  await page.getByRole('dialog').getByRole('button', { name: 'Chọn làm ưu tiên: R3' }).click()
  await page.getByLabel('Lý do ưu tiên').fill('Cần kiểm tra biên trên')
  const selected = page.waitForResponse(
    (response) => response.url().endsWith('/goals/g1/priorities') && response.status() === 201,
  )
  await page.getByText('Lưu ưu tiên').click()
  await expect(page.getByRole('dialog').getByText('Đã lưu ưu tiên.')).toBeVisible()
  return (await selected).json()
}
async function fill(page: Page) {
  await page.getByLabel('Việc cần làm').fill('Kiểm tra giá trị 6')
  await page.getByLabel('Kết quả mong đợi').fill('Từ chối 6')
  await page.getByLabel('Điều kiện hoàn thành').fill('Chạy kiểm thử')
}

test('mapped evidence leads to one edited suggestion, saved only on explicit acceptance', async ({
  page,
  request,
}) => {
  await page.setViewportSize({ width: 360, height: 800 })
  const before = await (await request.get(actions)).json()
  const writes: string[] = []
  page.on('request', (req) => {
    if (req.method() === 'POST' && req.url().endsWith('/plan-revisions')) writes.push(req.url())
  })
  const selected = await priority(page, true)
  const runs = '**/goals/g1/inference-runs'
  const save = '**/goals/g1/plan-revisions'
  const accepted = page.waitForResponse(runs)
  const matched = page.waitForResponse(async (response) => {
    if (!response.url().includes('/goals/g1/suggestions')) return false
    const { id } = await (await accepted).json()
    return (await response.json()).items.some((item: { runId: string }) => item.runId === id)
  })
  await generate(page).press('Enter')
  const response = await accepted
  expect(response.request().postDataJSON()).toEqual({
    taskKind: 'plan',
    goalRevisionId: 'gr3',
    focus: { type: 'priority', id: selected.priority.id },
    availableMinutes: null,
  })
  const { id } = await response.json()
  const suggestion = (await (await matched).json()).items.find(
    (item: { runId: string }) => item.runId === id,
  )
  const dialog = page.getByRole('dialog')
  await expect(dialog).toContainText(suggestion.step.task)
  await expect(dialog).toContainText(suggestion.reason)
  await edit(page).click()
  await expect(dialog.getByLabel('Việc cần làm')).toHaveValue(suggestion.step.task)
  await expect(dialog.getByLabel('Kết quả mong đợi')).toHaveValue(suggestion.step.expectedOutput)
  await expect(dialog.getByLabel('Điều kiện hoàn thành')).toHaveValue(
    suggestion.step.completionCondition,
  )
  await expect(dialog.getByLabel(/Số phút dự kiến/)).toHaveValue(
    String(suggestion.step.estimatedMinutes),
  )
  const edited = 'Nhật ký đối chiếu của tôi'
  await dialog.getByLabel('Kết quả mong đợi').fill(edited)
  expect(await dialog.evaluate((el) => el.scrollWidth <= el.clientWidth)).toBe(true)
  expect(await (await request.get(actions)).json()).toEqual(before)
  expect(writes).toHaveLength(0)
  const saved = page.waitForResponse(save)
  await dialog.getByRole('button', { name: 'Thêm vào kế hoạch' }).dblclick()
  const receipt = await saved
  expect(receipt.status()).toBe(201)
  expect(receipt.request().postDataJSON()).toEqual({
    priorityId: selected.priority.id,
    expectedPlanRevisionId: before.planRevisionId,
    suggestionVersionId: suggestion.versionId,
    step: { ...suggestion.step, expectedOutput: edited },
  })
  const { actionId } = await receipt.json()
  await dialog.getByRole('link', { name: 'Mở luyện tập' }).click()
  await expect(page.getByRole('heading', { name: suggestion.step.task })).toBeVisible()
  await page.reload()
  await expect(page.getByText(edited)).toBeVisible()
  expect(writes).toHaveLength(1)
  const after = await (await request.get(actions)).json()
  expect(after.items.slice(0, -1)).toEqual(before.items)
  expect(after.items.at(-1)).toMatchObject({
    id: actionId,
    sourcePriority: selected.priority,
    step: { ...suggestion.step, expectedOutput: edited },
  })
})

test('recovers the saved suggestion receipt when the append response is lost', async ({
  page,
  request,
}) => {
  await priority(page)
  const before = await (await request.get(actions)).json()
  await generate(page).click()
  await expect(edit(page)).toBeVisible()
  await page.route(
    '**/goals/g1/plan-revisions',
    async (route) => {
      expect((await route.fetch()).status()).toBe(201)
      await route.abort('failed')
    },
    { times: 1 },
  )
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByRole('link', { name: 'Mở luyện tập' })).toBeVisible()
  const after = await (await request.get(actions)).json()
  expect(after.items).toHaveLength(before.items.length + 1)
  await page.reload()
  await openGap(page)
  await expect(page.getByRole('link', { name: 'Mở luyện tập' })).toHaveAttribute(
    'href',
    new RegExp(`record=${after.items.at(-1).id}`),
  )
  await expect(page.getByRole('button', { name: 'Thêm vào kế hoạch' })).toHaveCount(0)
})

test('a dismissed preview keeps the plan and a failed request still permits manual entry', async ({
  page,
  request,
}) => {
  const { priority: current } = await priority(page)
  const before = await (await request.get(actions)).json()
  await page.reload()
  await openGap(page)
  await expect(page.getByRole('dialog')).toContainText(current.reason)
  const generated = page.waitForRequest('**/goals/g1/inference-runs')
  await generate(page).click()
  expect((await generated).postDataJSON().focus).toEqual({ type: 'priority', id: current.id })
  await expect(edit(page)).toBeVisible()
  await page.getByRole('button', { name: 'Bỏ gợi ý' }).click()
  await expect(generate(page)).toBeVisible()
  expect(await (await request.get(actions)).json()).toEqual(before)
  await request.post(`${control}/config`, { headers, data: { outcome: 'invalidOutput' } })
  await generate(page).click()
  await expect(page.getByRole('button', { name: 'Thử lại' })).toBeVisible()
  await manual(page).click()
  await expect(page.getByLabel('Việc cần làm')).toHaveValue('')
  await fill(page)
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText(/Đã thêm bước/)).toBeVisible()
  const after = await (await request.get(actions)).json()
  expect(after.items).toHaveLength(before.items.length + 1)
  expect(after.items.at(-1).sourcePriority.reason).toBe('Cần kiểm tra biên trên')
})

test('reload resumes the same pending run and cancellation leaves the plan untouched', async ({
  page,
  request,
}) => {
  await page.setViewportSize({ width: 320, height: 660 })
  await priority(page)
  const before = await (await request.get(actions)).json()
  const configured = await request.post(`${control}/config`, {
    headers,
    data: { outcome: 'pending' },
  })
  expect(configured.ok()).toBeTruthy()
  const admissions: string[] = []
  page.on('request', (req) => {
    if (req.url().endsWith('/goals/g1/inference-runs')) admissions.push(req.url())
  })
  const waiting = page
    .getByRole('dialog')
    .getByRole('status')
    .filter({ hasText: 'AI đang đề xuất bước tiếp theo…' })
  let release!: () => void
  const admission = new Promise<void>((resolve) => {
    release = resolve
  })
  await page.route(
    '**/goals/g1/inference-runs',
    async (route) => {
      await admission
      await route.continue()
    },
    { times: 1 },
  )
  const accepted = page.waitForResponse('**/goals/g1/inference-runs')
  await generate(page).dblclick()
  try {
    await expect(waiting).toBeInViewport({ ratio: 1 })
    await expect(waiting).toBeFocused()
    await expect(manual(page)).toBeDisabled()
    await expect(waiting.locator('svg')).toBeVisible()
    expect(
      await page
        .getByRole('dialog')
        .evaluate((element) => element.scrollWidth <= element.clientWidth),
    ).toBe(true)
  } finally {
    release()
  }
  const { id } = await (await accepted).json()
  const cancel = page.getByRole('button', { name: 'Hủy yêu cầu' })
  await expect(cancel).toBeVisible()
  await expect(waiting).toBeInViewport({ ratio: 1 })
  await expect(waiting).toBeFocused()
  await page.reload()
  await openGap(page)
  await expect(cancel).toBeVisible()
  await expect(waiting).toBeInViewport({ ratio: 1 })
  await expect(waiting).toBeFocused()
  const canceled = page.waitForResponse(`**/inference-runs/${id}/cancel`)
  await cancel.click()
  expect((await canceled).ok()).toBeTruthy()
  await expect(page.getByText('Đã hủy yêu cầu.')).toBeVisible()
  await expect(waiting).toHaveCount(0)
  await expect(manual(page)).toBeEnabled()
  expect(admissions).toHaveLength(1)
  expect(await (await request.get(actions)).json()).toEqual(before)
})

test('discard keeps priority and a lost save appends a linked step once', async ({
  page,
  request,
}) => {
  await page.setViewportSize({ width: 375, height: 812 })
  await priority(page)
  const before = await (await request.get(actions)).json()
  await manual(page).click()
  await page.getByText('Bỏ bản nháp').click()
  await expect(page.getByText(/Ưu tiên hiện tại:.*Cần kiểm tra/)).toBeVisible()
  await manual(page).click()
  await fill(page)
  await page.getByLabel(/Số phút dự kiến/).fill('0')
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText('Nhập số phút nguyên dương.')).toBeVisible()
  await page.getByLabel(/Số phút dự kiến/).fill('15')
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true)
  expect(
    (
      await new AxeBuilder({ page })
        .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa'])
        .analyze()
    ).violations,
  ).toEqual([])
  await page.route(
    '**/goals/g1/plan-revisions',
    async (route) => {
      expect((await route.fetch()).status()).toBe(201)
      await route.abort('failed')
    },
    { times: 1 },
  )
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText(/Chưa lưu được bước/)).toBeVisible()
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText(/Đã thêm bước/)).toBeVisible()
  const after = await (await request.get(actions)).json()
  expect(after.items).toHaveLength(before.items.length + 1)
  expect(after.items.at(-1).sourcePriority.reason).toBe('Cần kiểm tra biên trên')
})
async function advancePlan(request: Page['request']) {
  const other = await request.post('/api/v1/goals/g1/plan-revisions', {
    headers: { 'Idempotency-Key': 'other' },
    data: {
      priorityId: null,
      expectedPlanRevisionId: 'plan-r4',
      step: { task: 'Thay đổi ở tab khác', expectedOutput: 'a', completionCondition: 'b' },
    },
  })
  expect(other.status()).toBe(201)
}

test('a concurrent plan change blocks acceptance without discarding suggestion edits', async ({
  page,
  request,
}) => {
  await priority(page)
  await generate(page).click()
  await edit(page).click()
  await fill(page)
  await advancePlan(request)
  const changed = await (await request.get(actions)).json()
  const save = page.getByRole('button', { name: 'Thêm vào kế hoạch' })
  await save.click()
  await expect(page.getByRole('alert')).toContainText('Kế hoạch đã thay đổi')
  await expect(page.getByLabel('Việc cần làm')).toHaveValue('Kiểm tra giá trị 6')
  await expect(save).toBeDisabled()
  expect(await (await request.get(actions)).json()).toEqual(changed)
})

test('preserves drafts on plan conflicts and requires an explicit new base', async ({
  page,
  request,
}) => {
  await page.goto('/plan?goalId=g1')
  await page.getByRole('button', { name: 'Thêm bước' }).click()
  await fill(page)
  await advancePlan(request)
  const save = page.getByRole('dialog').getByRole('button', { name: 'Lưu bước' })
  await save.click()
  await expect(page.getByRole('alert')).toContainText('Kế hoạch đã thay đổi')
  await expect(page.locator('button').getByText('Thay đổi ở tab khác')).toBeVisible()
  await expect(page.getByLabel('Việc cần làm')).toHaveValue('Kiểm tra giá trị 6')
  await expect(save).toBeDisabled()
  await page.getByText('Dùng phiên bản mới').click()
  await save.click()
  await expect(page.getByText(/Đã thêm bước/)).toBeVisible()
})
test('never silently detaches an obsolete priority', async ({ page, request }) => {
  await priority(page)
  await manual(page).click()
  await fill(page)
  const e = await (await request.get('/api/v1/evidence/e1/revisions')).json()
  expect(
    (
      await request.patch('/api/v1/evidence/e1', {
        headers: { 'If-Match': e.etag },
        data: { title: 'New' },
      })
    ).status(),
  ).toBe(200)
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText(/Căn cứ đã thay đổi/)).toBeVisible()
  await page.getByText('Tiếp tục thủ công').click()
  await expect(page.getByLabel('Việc cần làm')).toHaveValue('Kiểm tra giá trị 6')
  await page.getByText('Thêm vào kế hoạch').click()
  await expect(page.getByText(/Đã thêm bước/)).toBeVisible()
  expect(
    (await (await request.get('/api/v1/goals/g1/actions')).json()).items.at(-1).sourcePriority,
  ).toBeNull()
})
