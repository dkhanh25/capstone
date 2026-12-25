import { screen } from '@testing-library/react'
import { HttpResponse, http } from 'msw'
import { expect, it } from 'vitest'
import { listGoalActions } from '@/api/generated/uc05-actions'
import {
  type CreateReview,
  createGoalReview,
  getGoalResume,
  listGoalHistory,
} from '@/api/generated/uc06-reviews'
import { renderWithProviders } from '@/test/render'
import { scenarios } from '../../../../contracts/uc06-reviews/fixture.json'
import { db, server } from '../../../mocks/node'
import { ReviewPage } from './index'

const data: CreateReview = {
  ...scenarios.review.request.body,
  actionId: 'a3',
  expectedPlanRevisionId: 'plan-r4',
  observation: 'blocked',
  nextChoice: 'reassess',
}
const key = { 'Idempotency-Key': 'review' }
it('keeps review writes independent, verifies result ownership, and binds cursors to the goal', async () => {
  const before = await listGoalActions('g1')
  const submit = () => createGoalReview('g1', data, key)
  const saved = await submit()
  expect(await submit()).toEqual(saved)
  expect(db.reviews).toHaveLength(1)
  expect(await listGoalActions('g1')).toEqual(before)
  expect((await getGoalResume('g1')).latestReview).toEqual(saved)
  expect(db.runs.size).toBe(0)
  const first = await listGoalHistory('g1', { limit: 1 })
  expect(first.items[0]?.kind).toBe('review')
  const cursor = first.nextCursor ?? ''
  expect(cursor).toBeTruthy()
  await expect(listGoalHistory('g2', { cursor })).rejects.toMatchObject({
    response: { status: 400 },
  })
  await expect(
    createGoalReview('g1', { ...data, resultIds: ['ar1'] }, { 'Idempotency-Key': 'different' }),
  ).rejects.toMatchObject({ response: { status: 422 } })
  await expect(
    createGoalReview(
      'g1',
      { ...data, expectedPlanRevisionId: null },
      { 'Idempotency-Key': 'stale' },
    ),
  ).rejects.toMatchObject({ response: { status: 409, data: { code: 'plan_changed' } } })
  db.settings.session = 'other'
  await expect(submit()).rejects.toMatchObject({ response: { status: 404 } })
})
it('removes revoked work from resume and strips event metadata', async () => {
  await createGoalReview(
    'g1',
    { ...data, evidenceRevisionId: 'er8', reflection: 'private note' },
    key,
  )
  db.evidence.length = 0
  expect(await getGoalResume('g1')).toMatchObject({ latestReview: null, hasRedactions: true })
  const history = await listGoalHistory('g1')
  expect(history.items[0]).toEqual({
    kind: 'redacted',
    eventId: expect.any(String),
    occurredAt: expect.any(String),
  })
  expect(JSON.stringify(history)).not.toContain('private note')
})
it('renders server-provided comparison notices and redaction without a resource link', async () => {
  server.use(
    http.get('*/api/v1/goals/g1/history', () =>
      HttpResponse.json(scenarios.listGoalHistory.response.body),
    ),
    http.get('*/api/v1/goals/g1/resume', () => HttpResponse.json(scenarios.redacted.response.body)),
  )
  renderWithProviders(<ReviewPage goalId="g1" />)
  expect(await screen.findByText(/Phương pháp đã đổi/)).toBeVisible()
  expect(await screen.findByText(/Nội dung không còn khả dụng/)).toBeVisible()
  expect(screen.queryByText('Testing boundary')).toBeNull()
})
