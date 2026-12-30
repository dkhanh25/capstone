import { expect, it } from 'vitest'
import {
  type CreateAssessmentRun,
  createAssessmentRun,
  getAssessmentRun,
} from '@/api/generated/assessment'
import { listGoalAssessments } from '@/api/generated/uc03-assessments'
import { cancelInferenceRun } from '@/api/generated/uc03-cancel'
import { recordAssessmentDispute } from '@/api/generated/uc03-dispute'
import { createDemoDb } from '../../../mocks/db/demo'
import { results } from '../../../mocks/handlers/assessments'
import { db } from '../../../mocks/node'
import { assessmentSource } from './model-origin'

const data: CreateAssessmentRun = {
  taskKind: 'assessment',
  goalRevisionId: 'gr3',
  criterionVersionIds: ['cv1'],
  evidenceRevisionIds: ['er8'],
  mappingDecisionIds: [],
}
const key = { 'Idempotency-Key': 'first' }
async function finish(k: string) {
  const { id } = await createAssessmentRun('g1', data, { 'Idempotency-Key': k })
  const job = db.runs.get(id)
  if (!job) throw Error('Missing job')
  job.created -= 3000
  return id
}
it('matches each run to a distinct snapshot and paginates authoritatively', async () => {
  const first = await finish('first')
  const second = await finish('second')
  const page = await listGoalAssessments('g1', { limit: 1 })
  expect(page.items[0]?.runId).toBe(second)
  const older = await listGoalAssessments('g1', { cursor: page.nextCursor ?? undefined })
  const item = older.items[0]
  expect(item?.runId).toBe(first)
  expect(item?.criteria[0]?.currentness).toBe('historical')
  expect((await getAssessmentRun(first)).resultRefs[0]).toMatchObject({
    assessmentId: item?.assessmentId,
  })
  expect((await cancelInferenceRun(second)).state).toBe('succeeded')
  expect(item?.criteria[0]?.conditions.flatMap((c) => c.citations.map((q) => q.excerpt))).toEqual([
    db.evidence[0]?.items[0]?.text,
  ])
})
it('keeps disputes append-only and rechecks access on replay', async () => {
  await finish('first')
  const post = () =>
    recordAssessmentDispute('as1', { reviewTarget: 'evidence', reason: 'Review' }, key)
  const saved = await post()
  expect(await post()).toEqual(saved)
  expect(db.disputes.size).toBe(1)
  await expect(
    recordAssessmentDispute(
      'as1',
      { reviewTarget: 'mapping', reason: 'Review' },
      { 'Idempotency-Key': 'other' },
    ),
  ).rejects.toMatchObject({ response: { status: 422 } })
  db.evidence.length = 0
  expect((await listGoalAssessments('g1')).items).toHaveLength(0)
  await expect(post()).rejects.toMatchObject({ response: { status: 404 } })
  await expect(createAssessmentRun('g1', data, key)).rejects.toMatchObject({
    response: { status: 404 },
  })
})
it('rejects unrelated criteria and decision IDs and hides foreign history', async () => {
  await expect(
    createAssessmentRun('g1', { ...data, criterionVersionIds: ['unknown'] }, key),
  ).rejects.toMatchObject({ response: { status: 404 } })
  await expect(
    createAssessmentRun('g1', { ...data, mappingDecisionIds: ['foreign'] }, key),
  ).rejects.toMatchObject({ response: { status: 404 } })
  db.settings.session = 'other'
  await expect(listGoalAssessments('g1')).rejects.toMatchObject({ response: { status: 404 } })
})

it('rejects duplicate revision IDs before checking access', async () => {
  await expect(
    createAssessmentRun('g1', { ...data, evidenceRevisionIds: ['er8', 'er8'] }, key),
  ).rejects.toMatchObject({
    response: {
      status: 422,
      data: { code: 'invalid_input', errors: [{ pointer: '#/evidenceRevisionIds' }] },
    },
  })
  expect(db.runs.size).toBe(0)
})

it('requires the current evidence and target role before queuing an assessment', async () => {
  const rejects = (body: CreateAssessmentRun, pointer: string) =>
    expect(createAssessmentRun('g1', body, key)).rejects.toMatchObject({
      response: { status: 422, data: { code: 'invalid_scope', errors: [{ pointer }] } },
    })
  await rejects({ ...data, evidenceRevisionIds: ['er7'] }, '#/evidenceRevisionIds')
  const pin = db.goals[0]?.goal.criteria.find((c) => c.criterionVersionId === 'cv1')
  if (!pin) throw Error('Missing criterion')
  pin.role = 'exploration'
  await rejects(data, '#/criterionVersionIds')
  expect(db.runs.size).toBe(0)
})

it('keeps the recorded sources of older and mixed assessments after provider changes', () => {
  expect(assessmentSource('fake-adapter')).toBe('Giả lập')
  expect(assessmentSource('fixture-adapter')).toBe('Giả lập')
  expect(assessmentSource('primary-v1, backup-v3')).toBe('AI trong Eterate')
})

it('seeds a current finding in the interactive mock only', () => {
  const demo = createDemoDb()
  expect(results(demo, 'g1')[0]).toMatchObject({
    evidenceRevisionIds: ['er8'],
    criteria: [{ criterionVersionId: 'cv1', currentness: 'current' }],
  })
  expect(results(demo, 'g2')).toEqual([])
  expect(createDemoDb({ dataset: 'empty' }).runs.size).toBe(0)
})
