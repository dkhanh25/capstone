import { expect, it } from 'vitest'
import { createAssessmentRun } from '@/api/generated/assessment'
import {
  listAssessmentGaps,
  savePlanStepDraft,
  selectAssessmentPriority,
} from '@/api/generated/uc04'
import { listGoalActions } from '@/api/generated/uc05-actions'
import { saveStep, selectPriority } from '../../../../contracts/uc04/fixture.json'
import { db } from '../../../mocks/node'

const headers = { 'Idempotency-Key': 'intent' }
async function assess() {
  const { id } = await createAssessmentRun(
    'g1',
    {
      taskKind: 'assessment',
      goalRevisionId: 'gr3',
      criterionVersionIds: ['cv1'],
      evidenceRevisionIds: ['er8'],
      mappingDecisionIds: [],
    },
    { 'Idempotency-Key': crypto.randomUUID() },
  )
  const run = db.runs.get(id)
  if (!run?.snapshot) throw Error('Missing snapshot')
  run.created -= 3000
  return listAssessmentGaps(run.snapshot.assessmentId)
}
it('keeps stable server gap IDs and rejects stale priority pointers', async () => {
  const first = await assess()
  expect(await listAssessmentGaps(first.assessmentId)).toEqual(first)
  const gapId = first.items.find((g) => g.basis.conditionRef === 'R3')?.basis.gapId ?? ''
  const request = { ...selectPriority.request.body, gapId }
  const submit = () => selectAssessmentPriority('g1', request, headers)
  const receipt = await submit()
  expect(await submit()).toEqual(receipt)
  expect((await listGoalActions('g1')).planRevisionId).toEqual(first.currentPlanRevisionId)
  await expect(
    selectAssessmentPriority('g1', request, { 'Idempotency-Key': 'race' }),
  ).rejects.toMatchObject({ response: { status: 409, data: { code: 'priority_changed' } } })
  const next = await assess()
  expect(next.items.some((g) => g.basis.gapId === gapId)).toBe(false)
  expect((await listAssessmentGaps(first.assessmentId)).items[0]?.currentness).toBe('historical')
  await expect(
    savePlanStepDraft('g1', { ...saveStep.request.body, priorityId: receipt.priority.id }, headers),
  ).rejects.toMatchObject({ response: { status: 409, data: { code: 'assessment_changed' } } })
  db.evidence.length = 0
  await expect(submit()).rejects.toMatchObject({ response: { status: 404 } })
})
it('appends once, keeps provenance and refuses a stale plan base', async () => {
  const page = await assess()
  const selected = await selectAssessmentPriority(
    'g1',
    { ...selectPriority.request.body, gapId: page.items[0]?.basis.gapId ?? '' },
    headers,
  )
  const input = { ...saveStep.request.body, priorityId: selected.priority.id }
  const save = () => savePlanStepDraft('g1', input, headers)
  const before = await listGoalActions('g1')
  const receipt = await save()
  expect(await save()).toEqual(receipt)
  expect(receipt.sourcePriority).toEqual(selected.priority)
  const after = await listGoalActions('g1')
  expect(after.items.slice(0, -1)).toEqual(before.items)
  expect(after.items.at(-1)?.id).toBe(receipt.actionId)
  await expect(savePlanStepDraft('g1', input, { 'Idempotency-Key': 'race' })).rejects.toMatchObject(
    { response: { status: 409, data: { code: 'plan_changed' } } },
  )
  db.settings.session = 'other'
  await expect(save()).rejects.toMatchObject({ response: { status: 404 } })
})
it('creates a manual step without an assessment', async () => {
  const receipt = await savePlanStepDraft(
    'g2',
    { priorityId: null, expectedPlanRevisionId: null, step: saveStep.request.body.step },
    headers,
  )
  expect(receipt.sourcePriority).toBeNull()
  expect((await listGoalActions('g2')).items).toHaveLength(1)
  expect(db.runs.size).toBe(0)
})
