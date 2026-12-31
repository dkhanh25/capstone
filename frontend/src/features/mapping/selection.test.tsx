import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { HttpResponse, http } from 'msw'
import { expect, it, vi } from 'vitest'
import { createEvidence, updateEvidence } from '@/api/generated/uc02-evidence'
import { EvidencePage } from '@/features/evidence'
import { renderWithProviders } from '@/test/render'
import { scenarios, setup } from '../../../../contracts/uc02-evidence/fixture.json'
import { db, server } from '../../../mocks/node'

const navigate = vi.hoisted(() => vi.fn())
vi.mock('@tanstack/react-router', async (importOriginal) => ({
  ...(await importOriginal<typeof import('@tanstack/react-router')>()),
  useNavigate: () => navigate,
}))
const confirm = 'Xác nhận gửi AI để đối chiếu'
function open() {
  const user = userEvent.setup()
  renderWithProviders(<EvidencePage search={{ goalId: 'g1' }} change={vi.fn()} />)
  return user
}
type User = ReturnType<typeof open>
async function click(user: User, name: string | RegExp) {
  await user.click(await screen.findByRole('button', { name }))
}
async function choose(user: User, name: RegExp = /v8/) {
  if (screen.queryByRole('dialog')) {
    await click(user, 'Chọn nhiều nguồn')
    await user.click(await screen.findByRole('checkbox', { name }))
    await waitFor(() => expect(screen.getByRole('checkbox', { name })).toBeChecked())
    return
  }
  await click(user, name)
  await click(user, 'Chọn để phân tích')
  expect(await screen.findByRole('radio', { name })).toBeChecked()
}
async function review(user: User) {
  await click(user, 'Chọn tiêu chí')
  await click(user, 'Xem phạm vi')
}

it('retains both sources and criterion choices across Back and submits only the reviewed scope once', {
  timeout: 15000,
}, async () => {
  const extra = await createEvidence(
    'g1',
    {
      ...scenarios.create.request.body,
      sourceKind: 'practice' as const,
      title: 'Bài tập bổ sung',
    },
    { 'Idempotency-Key': 'extra-source' },
  )
  const user = open()
  await screen.findByRole('button', { name: /v8/ })
  expect(screen.queryByRole('button', { name: 'Chọn tiêu chí' })).toBeNull()
  expect(screen.queryByRole('checkbox')).toBeNull()
  await choose(user)
  await choose(user, /Bài tập bổ sung/)
  await click(user, 'Chọn tiêu chí')
  const shared = screen.getByRole('checkbox', { name: /Chung/ })
  expect(shared).toBeChecked()
  await user.click(shared)
  expect(screen.getByRole('button', { name: 'Xem phạm vi' })).toBeDisabled()
  await click(user, 'Quay lại')
  await click(user, 'Chọn tiêu chí')
  expect(screen.getByRole('checkbox', { name: /Chung/ })).not.toBeChecked()
  await user.click(screen.getByRole('checkbox', { name: /Chung/ }))
  await click(user, 'Xem phạm vi')
  expect(screen.getByText(/Bài tập bổ sung, bản 1/)).toBeVisible()
  expect(screen.getByText(/, bản 8/)).toBeVisible()
  expect(screen.queryByRole('button', { name: /gửi AI để đánh giá/ })).toBeNull()
  await click(user, 'Quay lại')
  await click(user, 'Xem phạm vi')
  expect(db.mappings.size + db.runs.size).toBe(0)
  await user.dblClick(screen.getByRole('button', { name: confirm }))
  await waitFor(() => expect(db.mappings.size).toBe(1))
  expect([...db.mappings.values()][0]?.scope).toMatchObject({
    evidenceRevisionIds: ['er8', extra.current.revisionId].sort(),
    criterionVersionIds: ['cv1'],
  })
})

it('rejects a superseded source locally without replacing it or discarding the other source', async () => {
  await createEvidence(
    'g1',
    {
      ...scenarios.create.request.body,
      sourceKind: 'practice' as const,
      title: 'Bản còn hiệu lực',
    },
    { 'Idempotency-Key': 'other-source' },
  )
  const user = open()
  await choose(user)
  await choose(user, /Bản còn hiệu lực/)
  await review(user)
  await updateEvidence('e1', { title: 'Remote' }, { 'If-Match': setup.evidence.etag })
  await click(user, confirm)
  expect(await screen.findByRole('alert')).toHaveTextContent(/bản cũ/)
  expect(await screen.findByRole('radio', { name: /Bản còn hiệu lực/ })).toBeChecked()
  expect(screen.getAllByRole('radio', { checked: true })).toHaveLength(1)
  expect(db.mappings.size + db.runs.size).toBe(0)
})

it('keeps a failed submission on review, then retries using the same idempotency key', async () => {
  const user = open()
  await choose(user)
  await review(user)
  const keys: (string | null)[] = []
  const url = '*/goals/g1/inference-runs'
  server.use(
    http.post(url, ({ request }) => {
      keys.push(request.headers.get('Idempotency-Key'))
      return HttpResponse.error()
    }),
  )
  await click(user, confirm)
  expect(await screen.findByRole('alert')).toHaveTextContent(/Không thể bắt đầu/)
  expect(screen.getByText(/, bản 8/)).toBeVisible()
  await click(user, confirm)
  await waitFor(() => expect(keys).toHaveLength(2))
  expect(keys[0]).toBeTruthy()
  expect(keys[1]).toBe(keys[0])
  expect(db.mappings.size).toBe(0)
})

it('requires confirmation for direct assessment and detects a changed goal before submitting', async () => {
  const user = open()
  await choose(user)
  await click(user, 'Chọn tiêu chí')
  await user.click(screen.getByRole('radio', { name: 'Đánh giá trực tiếp' }))
  await click(user, 'Xem phạm vi')
  expect(screen.queryByRole('button', { name: confirm })).toBeNull()
  expect(db.runs.size).toBe(0)
  const row = db.goals[0]
  if (!row) throw Error('Missing goal')
  row.goal = { ...row.goal, revisionId: 'changed', revisionNo: row.goal.revisionNo + 1 }
  await click(user, 'Xác nhận gửi AI để đánh giá')
  expect(await screen.findByRole('alert')).toHaveTextContent(/Mục tiêu/)
  expect(screen.getByRole('checkbox', { name: /Chung/ })).toBeChecked()
  expect(db.runs.size).toBe(0)
  await click(user, 'Xem phạm vi')
  await click(user, 'Xác nhận gửi AI để đánh giá')
  await waitFor(() => expect(db.runs.size).toBe(1))
  expect(db.mappings.size).toBe(0)
})

it('opens the reviewed mapping on the findings route without starting an assessment', async () => {
  navigate.mockClear()
  const user = open()
  await choose(user)
  await click(user, 'Xem phạm vi')
  await click(user, confirm)
  await waitFor(() => expect(db.mappings.size).toBe(1))
  const job = [...db.mappings.values()][0]
  if (!job) throw Error('Missing mapping')
  job.created -= 3000
  await waitFor(
    () =>
      expect(navigate).toHaveBeenCalledWith({
        to: '/assessments',
        search: {
          goalId: 'g1',
          mapping: { runId: job.id, revision: 'gr3', sources: ['er8'], pins: ['cv1'] },
        },
      }),
    { timeout: 4500 },
  )
  expect(db.runs.size).toBe(0)
}, 10000)
