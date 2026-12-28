import { chromium, expect } from '@playwright/test'

const { LIVE_EMAIL: email, LIVE_PASSWORD: password, LIVE_GOAL_ID: id } = process.env
if (!email || !password || !id)
  throw Error('Set LIVE_EMAIL, LIVE_PASSWORD and LIVE_GOAL_ID for a disposable local fixture.')
if (!/^[a-f0-9-]{36}$/.test(id)) throw Error('Expected a local goal UUID')
const browser = await chromium.launch({ channel: process.env.LIVE_BROWSER || undefined })
const page = await browser.newPage({
  baseURL: 'http://127.0.0.1:4173',
  viewport: { width: 390, height: 844 },
})
page.setDefaultTimeout(15000)
const errors = []
page.on('response', (response) => {
  const url = new URL(response.url())
  if (url.pathname.startsWith('/api/v1/') && response.status() >= 400)
    errors.push([response.request().method(), url.pathname, response.status()])
})
try {
  await page.goto(`/evidence?goalId=${id}`)
  await page.getByLabel('Email', { exact: true }).fill(email)
  await page.getByLabel('Mật khẩu', { exact: true }).fill(password)
  await page.getByRole('button', { name: 'Đăng nhập', exact: true }).click()
  await page.getByLabel('Chọn bản này để đối chiếu').check()
  await page.getByRole('checkbox', { name: /Chung/ }).first().check()
  const submission = page.waitForResponse(
    (r) => r.url().endsWith('/inference-runs') && r.request().method() === 'POST',
  )
  await page.getByText('Bắt đầu đánh giá').click()
  const admitted = await submission
  expect(admitted.status()).toBe(202)
  const { taskKind, ...scope } = admitted.request().postDataJSON()
  expect(taskKind).toBe('assessment')
  expect(scope.mappingDecisionIds).toEqual([])
  const receiptRun = await admitted.json()
  expect(receiptRun.acceptedScope).toEqual(scope)
  const replay = await page.request.post(admitted.url(), {
    headers: {
      Authorization: await admitted.request().headerValue('authorization'),
      'Idempotency-Key': await admitted.request().headerValue('idempotency-key'),
    },
    data: { taskKind, ...scope },
  })
  expect(replay.status()).toBe(202)
  expect((await replay.json()).id).toBe(receiptRun.id)
  await page.getByText('Chọn ưu tiên R3').click({ timeout: 18000 })
  for (const [override, status, code] of [
    [{ mappingDecisionIds: [crypto.randomUUID()] }, 404, 'resource_not_found'],
    [{ criterionVersionIds: [crypto.randomUUID()] }, 404, 'resource_not_found'],
    [
      { evidenceRevisionIds: [...scope.evidenceRevisionIds, ...scope.evidenceRevisionIds] },
      422,
      'invalid_input',
    ],
  ]) {
    const rejection = await page.request.post(admitted.url(), {
      headers: {
        Authorization: await admitted.request().headerValue('authorization'),
        'Idempotency-Key': crypto.randomUUID(),
      },
      data: { taskKind, ...scope, ...override },
    })
    expect(rejection.status()).toBe(status)
    expect((await rejection.json()).code).toBe(code)
  }
  await page.getByLabel('Lý do ưu tiên').fill('Cần kiểm tra biên trên')
  await page.getByText('Lưu ưu tiên').click()
  await page.getByText('Đã lưu ưu tiên.').waitFor()
  await page.getByLabel('Việc cần làm').fill('Kiểm tra giá trị 6')
  await page.getByLabel('Kết quả mong đợi').fill('Từ chối 6')
  await page.getByLabel('Điều kiện hoàn thành').fill('Chạy kiểm thử')
  await page.getByLabel(/Số phút dự kiến/).fill('15')
  const saved = page.waitForResponse(
    (r) => r.url().endsWith('/plan-revisions') && r.request().method() === 'POST',
  )
  await page.getByText('Thêm vào kế hoạch').click()
  const receipt = await saved
  expect(receipt.status()).toBe(201)
  const { actionId } = await receipt.json()
  expect(actionId).toBeTruthy()
  await page.getByText(/Đã thêm bước/).waitFor()
  const reloaded = page.waitForResponse(
    (r) => new URL(r.url()).pathname.endsWith('/actions') && r.request().method() === 'GET',
  )
  await page.goto(`/plan?goalId=${id}`)
  expect((await (await reloaded).json()).items).toContainEqual(
    expect.objectContaining({ id: actionId }),
  )
  await page.getByText('Kiểm tra giá trị 6', { exact: true }).first().waitFor()

  expect(errors).toEqual([])
  console.log('Assessment and plan persisted on the local API.')
} catch (error) {
  console.error(errors)
  throw error
} finally {
  await browser.close()
}
