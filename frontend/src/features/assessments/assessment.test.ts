import { expect, it } from 'vitest'
import {
  type CreateAssessmentRun,
  createAssessmentRun,
  getAssessmentRun,
} from '@/api/generated/assessment'
import { listGoalAssessments } from '@/api/generated/uc03-assessments'
import { cancelInferenceRun } from '@/api/generated/uc03-cancel'
import { recordAssessmentDispute } from '@/api/generated/uc03-dispute'
import { db } from '../../../mocks/node'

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
    createAssessmentRun('g1', { ...data, criterionVersionIds: ['cv2'] }, key),
  ).rejects.toMatchObject({ response: { status: 400 } })
  await expect(
    createAssessmentRun('g1', { ...data, mappingDecisionIds: ['foreign'] }, key),
  ).rejects.toMatchObject({ response: { status: 400 } })
  db.settings.session = 'other'
  await expect(listGoalAssessments('g1')).rejects.toMatchObject({ response: { status: 404 } })
})
