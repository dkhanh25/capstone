import { describe, expect, it } from 'vitest'
import { pollInterval } from '@/features/assessments/hooks/use-assessment-run'
import { scenarios, setup } from '../../../contracts/assessment/fixture.json'
import { db } from '../../mocks/node'
import { createAssessmentRun, getAssessmentRun } from './generated/assessment'
import { createGoal, getGoal, listGoals, transitionGoal, updateGoal } from './generated/uc01-goals'
import { request, responseHeaders, sessionKey } from './http-client'

describe('generated client', () => {
  it('rejects invalid writes and preserves the current revision', async () => {
    const goal = await getGoal('g1')
    const headers = { 'If-Match': String(responseHeaders(goal)?.etag) }
    await expect(updateGoal('g1', { title: ' ' }, headers)).rejects.toMatchObject({
      response: { status: 422, data: { errors: [{ pointer: '/title' }] } },
    })
    const changed = await updateGoal('g1', { title: 'New goal' }, headers)
    expect(changed.revisionNo).toBe(goal.revisionNo + 1)
    expect((await getGoal('g1')).title).toBe('New goal')
  })
  it('injects a transient failure once and keeps the other account isolated', async () => {
    db.settings.failure = '503'
    await expect(listGoals()).rejects.toMatchObject({ response: { status: 503 } })
    expect((await listGoals()).items).toHaveLength(5)
    db.settings.session = 'other'
    expect((await listGoals()).items).toHaveLength(0)
    await expect(getGoal('g1')).rejects.toMatchObject({ response: { status: 404 } })
  })
  it('replays writes and rejects a changed intent', async () => {
    const headers = { 'Idempotency-Key': 'goal-test-01' }
    const body = { title: 'Build', minutesPerSession: 15, skillContext: null, criteria: [] }
    const first = await createGoal(body, headers)
    expect(await createGoal(body, headers)).toEqual(first)
    expect((await listGoals()).items).toHaveLength(6)
    await expect(createGoal({ ...body, title: 'Different' }, headers)).rejects.toMatchObject({
      response: { status: 409 },
    })
  })
  it('keeps the revision when pausing and requires current etags', async () => {
    const goal = await getGoal('g1')
    const headers = { 'If-Match': String(responseHeaders(goal)?.etag) }
    const paused = await transitionGoal('g1', { event: 'pause' }, headers)
    expect(paused).toMatchObject({ state: 'paused', revisionId: goal.revisionId })
    await expect(updateGoal('g1', { title: 'Changed' }, headers)).rejects.toMatchObject({
      response: { status: 412 },
    })
  })
  it('rejects credentials outside the API and clears an expired session', async () => {
    localStorage.setItem(sessionKey, 'fixture-token')
    await expect(request({ url: 'https://example.org/api/v1/goals' })).rejects.toThrow(
      'Unexpected API destination',
    )
    db.settings.session = 'expired'
    await expect(listGoals()).rejects.toMatchObject({ response: { status: 401 } })
    expect(localStorage.getItem(sessionKey)).toBeNull()
  })
  it.each([
    'partial',
    'historical',
    'timeout',
    'canceled',
    'invalidOutput',
    'insufficient',
  ] as const)('polls until %s', async (outcome) => {
    db.settings.outcome = outcome
    const headers = { 'Idempotency-Key': 'assessment-test' }
    const data = { ...setup.post.body, taskKind: 'assessment' as const }
    const run = await createAssessmentRun('g1', data, headers)
    expect(responseHeaders(run)?.location).toBe(`/api/v1/inference-runs/${run.id}`)
    expect(pollInterval(await getAssessmentRun(run.id))).toBe(2000)
    const job = db.runs.get(run.id)
    if (!job) throw Error('Missing job')
    job.created -= 3000
    const final = await getAssessmentRun(run.id)
    const { state, reason, resultRefs } = scenarios[outcome].http.final.body
    expect(final).toMatchObject({ state, reason, resultRefs })
    expect(pollInterval(final)).toBe(false)
    expect(await createAssessmentRun('g1', data, headers)).toEqual(run)
    expect(db.runs.size).toBe(1)
  })
})
