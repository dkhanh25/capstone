import { z } from 'zod'
import { scenarios } from '../../../contracts/uc05-progress/fixture.json'
import type { PlanRunStatus } from '../../src/api/generated/assessment'
import type { PrioritySelection } from '../../src/api/generated/uc04'
import type { Suggestion } from '../../src/api/generated/uc05-progress'
import type { Config, DB } from '../db/create-db'
import { gaps, getPlan } from './planning'
import { receipt } from './receipt'
import { json, problem } from './responses'

export type PlanRun = {
  id: string
  goalId: string
  priority: PrioritySelection
  minutes: number
  created: number
  deadlineAt: string
  outcome: Config['outcome']
  suggestion?: Suggestion
}
const input = z.strictObject({
  taskKind: z.literal('plan'),
  goalRevisionId: z.string().min(1),
  focus: z.strictObject({ type: z.literal('priority'), id: z.string().min(1) }),
  availableMinutes: z.number().int().positive().nullable(),
})

export function admitPlan(db: DB, req: Request, goalId: string, body: unknown) {
  const parsed = input.safeParse(body)
  if (!parsed.success) return problem(422, 'invalid_input')
  const { goalRevisionId, focus, availableMinutes } = parsed.data
  const goal = db.goals.find((row) => row.goal.id === goalId)?.goal
  if (!goal) return problem(404)
  const plan = getPlan(db, goalId)
  const priority = plan.priorities.find((row) => row.id === focus.id)
  if (!priority) return problem(404)
  return receipt(db, req, 'createAssessmentRun', goalId, parsed.data, () => {
    if (goal.revisionId !== goalRevisionId) return problem(422, 'invalid_scope', '#/goalRevisionId')
    const gap = gaps(db, goalId).find((row) => row.basis.gapId === priority.basis.gapId)
    if (gap?.currentness !== 'current') return problem(409, 'assessment_changed')
    if (plan.priorities.at(-1)?.id !== focus.id) return problem(409, 'priority_changed')
    const id = `rp${++db.next}`
    const deadlineAt = new Date(Date.now() + 120000).toISOString()
    const minutes = availableMinutes ?? goal.minutesPerSession ?? 30
    db.planRuns.set(id, {
      id,
      goalId,
      priority,
      minutes,
      created: Date.now(),
      deadlineAt,
      outcome: db.settings.outcome,
    })
    const acceptedScope = { goalRevisionId, focus, minutes }
    return json({ id, state: 'pending', acceptedScope, deadlineAt }, 202, {
      Location: `/api/v1/inference-runs/${id}`,
    })
  })
}

function status(run: PlanRun): PlanRunStatus {
  const { id, deadlineAt, outcome, created } = run
  const base = { id, taskKind: 'plan' as const, deadlineAt, resultRefs: [] }
  if (outcome === 'canceled') return { ...base, state: 'canceled', reason: 'canceled_by_owner' }
  if (Date.now() >= Date.parse(deadlineAt) && outcome === 'pending')
    return { ...base, state: 'failed', reason: 'timed_out' }
  if (Date.now() - created < 1200 || outcome === 'pending')
    return { ...base, state: 'pending', reason: null }
  if (outcome === 'timeout' || outcome === 'invalidOutput')
    return {
      ...base,
      state: 'failed',
      reason: outcome === 'timeout' ? 'timed_out' : 'invalid_output',
    }
  return { ...base, state: 'succeeded', reason: null }
}

export function planStatus(db: DB, id: string, cancel: boolean) {
  const run = db.planRuns.get(id)
  if (!run || !db.goals.some((row) => row.goal.id === run.goalId)) return problem(404)
  if (cancel && status(run).state === 'pending') run.outcome = 'canceled'
  return json(status(run))
}

const [example, unrelated] = scenarios.suggestions.response.body.items
function suggest(run: PlanRun, versionNo: number): Suggestion {
  return {
    id: `s-${run.priority.basis.gapId}`,
    versionId: `sv${run.id}`,
    versionNo,
    runId: run.id,
    currentness: run.outcome === 'historical' ? 'stale' : 'current',
    basis: run.priority.basis,
    actionId: null,
    kind: 'clarify',
    step: {
      task: 'Đối chiếu ca kiểm thử của bạn với điều kiện đang thiếu minh chứng.',
      expectedOutput: 'Ghi chú về phạm vi của ca kiểm thử.',
      completionCondition: 'Ghi rõ phần đã kiểm tra và phần cần bổ sung.',
      estimatedMinutes: Math.min(run.minutes, 10),
    },
    reason: run.priority.reason,
    sources: run.outcome === 'insufficient' ? [] : (example?.sources ?? []),
    latestFeedback: null,
    savedActionId: null,
    createdAt: new Date(run.created + 1200).toISOString(),
  }
}

export function listSuggestions(db: DB, req: Request, goalId: string) {
  if (!db.goals.some((row) => row.goal.id === goalId)) return problem(404)
  const params = new URL(req.url).searchParams
  const cursor = params.get('cursor') ?? '0'
  const limit = Number(params.get('limit') ?? 20)
  if (!/^\d+$/.test(cursor) || !Number.isInteger(limit) || limit < 1 || limit > 100)
    return problem(400)
  const latest = new Map<string, Suggestion>()
  const current = new Set(
    gaps(db, goalId)
      .filter((gap) => gap.currentness === 'current')
      .map((gap) => gap.basis.gapId),
  )
  for (const run of db.planRuns.values()) {
    if (run.goalId !== goalId || status(run).state !== 'succeeded') continue
    const gapId = run.priority.basis.gapId
    run.suggestion ??= suggest(run, (latest.get(gapId)?.versionNo ?? 0) + 1)
    if (!current.has(gapId)) run.suggestion.currentness = 'stale'
    latest.delete(gapId)
    latest.set(gapId, run.suggestion)
  }
  const items = [...latest.values()].reverse()
  // A different focus on page one makes selection by position fail in the demo.
  if (goalId === 'g1' && unrelated && items.length) items.unshift(unrelated as Suggestion)
  const start = Number(cursor)
  if (start > items.length) return problem(400)
  const end = start + (start === 0 ? 1 : limit)
  return json({
    goalId,
    items: items.slice(start, end),
    nextCursor: end < items.length ? String(end) : null,
  })
}
