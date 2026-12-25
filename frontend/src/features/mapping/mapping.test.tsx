import { screen } from '@testing-library/react'
import { expect, it } from 'vitest'
import {
  type CreateMappingRun,
  createAssessmentRun,
  getAssessmentRun,
} from '@/api/generated/assessment'
import { cancelInferenceRun } from '@/api/generated/uc03-cancel'
import {
  type CreateDecision,
  listMappingProposals,
  recordMappingDecision,
} from '@/api/generated/uc03-mapping'
import { renderWithProviders } from '@/test/render'
import { db } from '../../../mocks/node'
import { Review } from './review'
import { conditionsFor, passage, type Scope } from './scope'

const data: CreateMappingRun = {
  taskKind: 'mapping',
  goalRevisionId: 'gr3',
  evidenceRevisionIds: ['er8'],
  criterionVersionIds: ['cv1'],
}
const key = { 'Idempotency-Key': 'test' }
const create = () => createAssessmentRun('g1', data, key)
async function ready() {
  const { id } = await create()
  const job = db.mappings.get(id)
  if (!job) throw Error('Missing job')
  job.created -= 3000
  return job
}
it('uses the mapping branch, replays admission and honors completion before cancel', async () => {
  const response = await create()
  expect(response.acceptedScope).not.toHaveProperty('mappingDecisionIds')
  expect(await create()).toEqual(response)
  expect(db.mappings.size).toBe(1)
  await expect(listMappingProposals(response.id)).rejects.toMatchObject({
    response: { status: 409 },
  })
  const job = await ready()
  expect(await cancelInferenceRun(job.id)).toMatchObject({
    taskKind: 'mapping',
    state: 'succeeded',
    resultRefs: [],
  })
  const first = await listMappingProposals(job.id, { limit: 1 })
  const second = await listMappingProposals(job.id, { cursor: first.nextCursor ?? undefined })
  expect(second.items[0]?.original.conditionRef).toBe('R2')
  expect(first.items[0]?.original.excerpt).toEqual(second.items[0]?.original.excerpt)
})
it('protects decisions against lost responses, concurrent tabs, superseded inputs and revoked access', async () => {
  const job = await ready()
  const id = job.proposals[0]?.proposalId ?? ''
  const payload: CreateDecision = {
    choice: 'confirm',
    expectedDecisionId: null,
    reason: null,
    correction: null,
  }
  const post = () => recordMappingDecision(id, payload, key)
  const first = await post()
  expect(await post()).toEqual(first)
  const other = { 'Idempotency-Key': 'other' }
  await expect(recordMappingDecision(id, payload, other)).rejects.toMatchObject({
    response: { status: 409, data: { code: 'decision_changed' } },
  })
  await expect(
    recordMappingDecision(id, { ...payload, choice: 'reject' }, key),
  ).rejects.toMatchObject({ response: { status: 409, data: { code: 'idempotency_conflict' } } })
  const changed = { ...payload, expectedDecisionId: first.decisionId }
  await expect(
    recordMappingDecision(
      id,
      {
        ...changed,
        choice: 'correct',
        correction: {
          criterionVersionId: 'cv1',
          conditionRef: 'R1',
          evidenceRevisionId: 'er8',
          start: 0,
          end: 20001,
        },
      },
      other,
    ),
  ).rejects.toMatchObject({ response: { status: 422 } })
  job.outcome = 'historical'
  await expect(recordMappingDecision(id, changed, other)).rejects.toMatchObject({
    response: { status: 409, data: { code: 'mapping_stale' } },
  })
  expect(await post()).toEqual(first)
  expect(job.decisions).toHaveLength(1)
  db.evidence.length = 0
  await expect(post()).rejects.toMatchObject({ response: { status: 404 } })
  await expect(create()).rejects.toMatchObject({ response: { status: 404 } })
  await expect(listMappingProposals(job.id)).rejects.toMatchObject({ response: { status: 404 } })
})
it.each(['invalidOutput', 'timeout', 'canceled'] as const)(
  'never exposes output after %s',
  async (outcome) => {
    db.settings.outcome = outcome
    const job = await ready()
    expect(await getAssessmentRun(job.id)).toMatchObject({
      state: outcome === 'canceled' ? 'canceled' : 'failed',
      resultRefs: [],
    })
    await expect(listMappingProposals(job.id)).rejects.toMatchObject({ response: { status: 409 } })
  },
)
async function scopeFor(id: string): Promise<Scope> {
  const pin = db.goals[0]?.goal.criteria[0]
  const source = db.evidence[0]?.items[0]
  if (!pin || !source) throw Error('Missing seed')
  return { id, goalRevisionId: 'gr3', conditions: await conditionsFor(pin), sources: [source] }
}
it('counts code points and rejects unknown conditions and out of range offsets', async () => {
  const scope = await scopeFor('rm')
  scope.sources = scope.sources.map((s) => ({ ...s, text: '🙂áé' }))
  const t = {
    criterionVersionId: 'cv1',
    conditionRef: 'R1',
    evidenceRevisionId: 'er8',
    start: 1,
    end: 3,
  }
  expect(passage(scope, t)).toBe('áé')
  expect(passage(scope, { ...t, conditionRef: 'ghost' })).toBeUndefined()
  expect(passage(scope, { ...t, end: 4 })).toBeUndefined()
})
it('hides fabricated quotes and decision controls', async () => {
  const job = await ready()
  const p = job.proposals[0]
  if (!p) throw Error('Missing proposal')
  p.original = { ...p.original, excerpt: 'fabricated' }
  renderWithProviders(<Review scope={await scopeFor(job.id)} />)
  expect(await screen.findByRole('alert')).toHaveTextContent('không khớp')
  expect(screen.queryByText('fabricated')).toBeNull()
  expect(screen.queryByRole('radio')).toBeNull()
})
it('explains a successful run without associations', async () => {
  db.settings.outcome = 'insufficient'
  const job = await ready()
  renderWithProviders(<Review scope={await scopeFor(job.id)} />)
  expect(await screen.findByText(/Chưa tìm thấy đoạn/)).toBeVisible()
})
