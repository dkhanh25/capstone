import { expect, it } from 'vitest'
import { createAssessmentRun, getAssessmentRun } from '@/api/generated/assessment'
import { cancelInferenceRun } from '@/api/generated/uc03-cancel'
import {
  getPriorityOrder,
  listAssessmentGaps,
  type PrioritySelection,
  savePlanStepDraft,
  selectAssessmentPriority,
} from '@/api/generated/uc04'
import { listGoalActions } from '@/api/generated/uc05-actions'
import { listGoalSuggestions } from '@/api/generated/uc05-progress'
import { saveStep, selectPriority } from '../../../../contracts/uc04/fixture.json'
import { db } from '../../../mocks/node'
import { checkContext, findSuggestion, matchesScope, planRequest } from './suggestion'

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

async function choosePriority() {
  const page = await assess()
  const { priority, basePlanRevisionId } = await selectAssessmentPriority(
    'g1',
    { ...selectPriority.request.body, gapId: page.items[0]?.basis.gapId ?? '' },
    headers,
  )
  return { goalId: 'g1', priority, revision: 'gr3', base: basePlanRevisionId }
}

async function generate(priority: PrioritySelection) {
  const request = planRequest({ goalId: 'g1', priority, revision: 'gr3', base: null })
  const run = await createAssessmentRun('g1', request, { 'Idempotency-Key': crypto.randomUUID() })
  const job = db.planRuns.get(run.id)
  if (!job || !('focus' in run.acceptedScope)) throw Error('Expected priority run')
  return { run: { ...run, acceptedScope: run.acceptedScope }, job }
}

it('matches the priority, revision and exact run across pages and saves one edited version', async () => {
  const context = await choosePriority()
  const { priority, base } = context
  const request = planRequest(context)
  expect(request).toEqual({
    taskKind: 'plan',
    goalRevisionId: 'gr3',
    focus: { type: 'priority', id: priority.id },
    availableMinutes: null,
  })
  expect((await getPriorityOrder('g1')).items[0]).toMatchObject(priority)
  const before = await listGoalActions('g1')
  const { run, job } = await generate(priority)
  expect(matchesScope(run, request)).toBe(true)
  expect(run.acceptedScope.minutes).toBe(15)
  expect(matchesScope(run, { ...request, goalRevisionId: 'old' })).toBe(false)
  expect(
    matchesScope(run, { ...request, focus: { type: 'priority', id: priority.basis.gapId } }),
  ).toBe(false)
  expect((await getAssessmentRun(run.id)).state).toBe('pending')
  job.created -= 3000
  expect(await getAssessmentRun(run.id)).toMatchObject({
    taskKind: 'plan',
    state: 'succeeded',
    resultRefs: [],
  })
  const page = await listGoalSuggestions('g1')
  expect(page.nextCursor).toBeTruthy()
  expect(page.items.some((item) => item.runId === run.id)).toBe(false)
  const suggestion = await findSuggestion('g1', priority, run.id)
  if (!suggestion) throw Error('Missing suggestion on second page')
  expect(suggestion.runId).toBe(run.id)
  expect(suggestion.basis).toEqual(priority.basis)
  expect(await listGoalActions('g1')).toEqual(before)
  const input = {
    priorityId: priority.id,
    expectedPlanRevisionId: base,
    suggestionVersionId: suggestion.versionId,
    step: { ...suggestion.step, expectedOutput: 'Ghi chú đã chỉnh sửa' },
  }
  await expect(
    savePlanStepDraft('g1', { ...input, suggestionVersionId: suggestion.id }, headers),
  ).rejects.toMatchObject({ response: { status: 422 } })
  const save = () => savePlanStepDraft('g1', input, headers)
  const saved = await save()
  expect(await save()).toEqual(saved)
  expect((await findSuggestion('g1', priority, run.id))?.savedActionId).toBe(saved.actionId)
  expect(await checkContext(context)).toBe('plan_changed')
  await expect(
    savePlanStepDraft('g1', input, { 'Idempotency-Key': 'duplicate' }),
  ).rejects.toMatchObject({ response: { status: 409 } })
  const after = await listGoalActions('g1')
  expect(after.items.slice(0, -1)).toEqual(before.items)
  expect(after.items.at(-1)).toMatchObject({
    id: saved.actionId,
    step: input.step,
    sourcePriority: priority,
  })
})

it('rejects outdated goal revisions and priorities before admitting a plan run', async () => {
  const context = await choosePriority()
  const request = planRequest(context)
  await expect(
    createAssessmentRun('g1', { ...request, goalRevisionId: 'old' }, headers),
  ).rejects.toMatchObject({ response: { status: 422, data: { code: 'invalid_scope' } } })
  await selectAssessmentPriority(
    'g1',
    {
      ...selectPriority.request.body,
      gapId: context.priority.basis.gapId,
      expectedPriorityId: context.priority.id,
    },
    { 'Idempotency-Key': 'replace' },
  )
  expect(await checkContext(context)).toBe('priority_changed')
  await expect(createAssessmentRun('g1', request, headers)).rejects.toMatchObject({
    response: { status: 409, data: { code: 'priority_changed' } },
  })
  expect(db.planRuns.size).toBe(0)
})

it('isolates canceled and failed jobs from the assessment and leaves the plan alone', async () => {
  const { priority } = await choosePriority()
  const before = await listGoalActions('g1')
  db.settings.outcome = 'pending'
  const { run } = await generate(priority)
  expect(await cancelInferenceRun(run.id)).toMatchObject({
    state: 'canceled',
    reason: 'canceled_by_owner',
    resultRefs: [],
  })
  db.settings.outcome = 'invalidOutput'
  const failed = await generate(priority)
  failed.job.created -= 3000
  expect(await getAssessmentRun(failed.run.id)).toMatchObject({
    state: 'failed',
    reason: 'invalid_output',
  })
  expect(await findSuggestion('g1', priority, run.id)).toBeUndefined()
  expect(await findSuggestion('g1', priority, failed.run.id)).toBeUndefined()
  expect(await listGoalActions('g1')).toEqual(before)
  expect(db.runs.size).toBe(1)
})

it('never substitutes a different goal, gap or latest version for a superseded run', async () => {
  const { priority } = await choosePriority()
  const first = await generate(priority)
  first.job.created -= 3000
  const second = await generate(priority)
  second.job.created -= 2000
  expect(await findSuggestion('g1', priority, first.run.id)).toBeUndefined()
  expect(await findSuggestion('g2', priority, second.run.id)).toBeUndefined()
  const other = { ...priority, basis: { ...priority.basis, gapId: 'another-gap' } }
  expect(await findSuggestion('g1', other, second.run.id)).toBeUndefined()
  const aborted = AbortSignal.abort()
  await expect(findSuggestion('g1', priority, second.run.id, aborted)).rejects.toMatchObject({
    code: 'ERR_CANCELED',
  })
  expect(await findSuggestion('g1', priority, second.run.id)).toMatchObject({
    runId: second.run.id,
    versionNo: 2,
  })
})
