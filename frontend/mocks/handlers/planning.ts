import { z } from 'zod'
import { readGaps } from '../../../contracts/uc04/fixture.json'
import { setup } from '../../../contracts/uc05-actions/fixture.json'
import type { Gap, PrioritySelection } from '../../src/api/generated/uc04'
import type { Action } from '../../src/api/generated/uc05-actions'
import type { DB } from '../db/create-db'
import { results } from './assessments'
import { logEvent } from './events'
import { receipt } from './receipt'
import { json, problem } from './responses'

export type Plan = { revision: string | null; priorities: PrioritySelection[]; items: Action[] }
const text = z.string().trim().min(1)
const id = z.string().regex(/^[A-Za-z0-9_-]+$/)
const select = z.strictObject({ gapId: id, expectedPriorityId: id.nullable(), reason: text })
const draft = z.strictObject({
  priorityId: id.nullable(),
  expectedPlanRevisionId: id.nullable(),
  suggestionVersionId: id.nullable().optional(),
  step: z.strictObject({
    task: text,
    expectedOutput: text,
    completionCondition: text,
    estimatedMinutes: z.number().int().positive().optional(),
  }),
})

export function getPlan(db: DB, goalId: string): Plan {
  const prior = db.plans.get(goalId)
  if (prior) return prior
  const plan: Plan = {
    revision: goalId === setup.goalId ? setup.planRevisionId : null,
    priorities: [],
    items: goalId === setup.goalId ? (structuredClone(setup.actions) as Action[]) : [],
  }
  db.plans.set(goalId, plan)
  return plan
}
export function gaps(db: DB, goalId: string, assessmentId?: string) {
  return results(db, goalId)
    .filter((a) => !assessmentId || a.assessmentId === assessmentId)
    .flatMap((a) =>
      a.criteria.flatMap((c) => {
        const conditions =
          db.published.find((p) => p.criterionVersionId === c.criterionVersionId)?.content
            .conditions ?? db.personal.find((p) => p.versionId === c.criterionVersionId)?.conditions
        return c.conditions.flatMap((r): Gap[] => {
          if (!r.gapId || r.finding === 'supported') return []
          const expected = conditions?.find((row) => row.ref === r.conditionRef)?.text
          const sample = readGaps.response.body.items[0]
          const suggestion =
            sample?.basis.criterionVersionId === c.criterionVersionId &&
            sample?.basis.conditionRef === r.conditionRef &&
            c.support === 'partial'
              ? sample.suggestedReason
              : null
          return [
            {
              basis: {
                gapId: r.gapId,
                assessmentId: a.assessmentId,
                criterionVersionId: c.criterionVersionId,
                conditionRef: r.conditionRef,
                evidenceRevisionIds: a.evidenceRevisionIds,
              },
              currentness: expected ? c.currentness : 'stale',
              kind:
                r.finding === 'unmet'
                  ? 'observed_unmet'
                  : r.finding === 'conflicting'
                    ? 'conflicting_evidence'
                    : 'missing_evidence',
              expectedCondition: expected ?? 'Điều kiện không còn khả dụng.',
              observedSupport: r.reason,
              citations: r.citations.map(({ evidenceRevisionId, start, end, excerpt }) => ({
                evidenceRevisionId,
                start,
                end,
                excerpt,
              })),
              suggestedReason: suggestion ?? r.reason,
            },
          ]
        })
      }),
    )
}
export async function planning(db: DB, req: Request, resource: string, op: string) {
  const read = op === 'listAssessmentGaps'
  const goalId = read
    ? [...db.runs.values()].find((r) => r.snapshot?.assessmentId === resource)?.goalId
    : resource
  if (!goalId || !db.goals.some((g) => g.goal.id === goalId)) return problem(404)
  const plan = getPlan(db, goalId)
  const currentPriorityId = plan.priorities.at(-1)?.id ?? null
  if (read) {
    if (!results(db, goalId).some((a) => a.assessmentId === resource)) return problem(404)
    return json({
      goalId,
      assessmentId: resource,
      currentPriorityId,
      currentPlanRevisionId: plan.revision,
      items: gaps(db, goalId, resource),
    })
  }
  if (op === 'getPriorityOrder') {
    const priority = plan.priorities.at(-1)
    const gap = priority && gaps(db, goalId).find((row) => row.basis.gapId === priority.basis.gapId)
    return json({
      goalId,
      items: priority ? [{ ...priority, currentness: gap?.currentness ?? 'stale' }] : [],
      basePlanRevisionId: plan.revision,
    })
  }
  if (op === 'listGoalActions') {
    const params = new URL(req.url).searchParams
    const rows = plan.items.filter(
      (row) => !params.has('state') || params.get('state') === row.state,
    )
    const cursor = params.get('cursor') ?? '0',
      limit = params.get('limit') ?? '20'
    if (
      !/^\d+$/.test(cursor) ||
      !/^\d+$/.test(limit) ||
      Number(cursor) > rows.length ||
      Number(limit) < 1 ||
      Number(limit) > 100
    )
      return problem(400)
    const end = Number(cursor) + Number(limit)
    return json({
      goalId,
      planRevisionId: plan.revision,
      items: rows.slice(Number(cursor), end),
      nextCursor: end < rows.length ? String(end) : null,
    })
  }
  const body: unknown = await req.json().catch(() => null)
  if (op === 'selectAssessmentPriority') {
    const parsed = select.safeParse(body)
    if (!parsed.success) return problem(422, 'invalid_priority')
    const { gapId, expectedPriorityId, reason } = parsed.data
    const gap = gaps(db, goalId).find((g) => g.basis.gapId === gapId)
    if (!gap) return problem(404)
    return receipt(db, req, op, goalId, parsed.data, () => {
      if (gap.currentness !== 'current') return problem(409, 'assessment_changed')
      if ((plan.priorities.at(-1)?.id ?? null) !== expectedPriorityId)
        return problem(409, 'priority_changed')
      const priority = { id: `pr${++db.next}`, basis: gap.basis, reason }
      plan.priorities.push(priority)
      return json({ goalId, priority, basePlanRevisionId: plan.revision }, 201)
    })
  }
  const manual = op === 'appendManualAction'
  if (
    manual &&
    !draft.omit({ priorityId: true, suggestionVersionId: true }).safeParse(body).success
  )
    return problem(422, 'invalid_plan_step')
  const parsed = draft.safeParse(manual ? { ...(body as object), priorityId: null } : body)
  if (!parsed.success) return problem(422, 'invalid_plan_step')
  const { priorityId, expectedPlanRevisionId, step, suggestionVersionId } = parsed.data
  const sourcePriority = plan.priorities.find((p) => p.id === priorityId) ?? null
  const gap =
    sourcePriority && gaps(db, goalId).find((g) => g.basis.gapId === sourcePriority.basis.gapId)
  if (priorityId && (!sourcePriority || !gap)) return problem(404)
  return receipt(db, req, op, goalId, parsed.data, () => {
    if (gap && gap.currentness !== 'current') return problem(409, 'assessment_changed')
    if (priorityId && plan.priorities.at(-1)?.id !== priorityId)
      return problem(409, 'priority_changed')
    if (plan.revision !== expectedPlanRevisionId) return problem(409, 'plan_changed')
    const suggestion = suggestionVersionId
      ? [...db.planRuns.values()].find(
          (run) => run.goalId === goalId && run.suggestion?.versionId === suggestionVersionId,
        )?.suggestion
      : null
    if (
      suggestionVersionId &&
      (!suggestion ||
        suggestion.basis?.gapId !== gap?.basis.gapId ||
        suggestion.savedActionId ||
        suggestion.currentness !== 'current')
    )
      return problem(422, 'invalid_plan_step')
    const previousPlanRevisionId = plan.revision
    const actionId = `act${++db.next}`
    if (suggestion) suggestion.savedActionId = actionId
    plan.revision = `plan-r${db.next}`
    logEvent(db, goalId, 'plan_revision', plan.revision, 'Thêm bước vào kế hoạch')
    plan.items.push({
      id: actionId,
      revisionId: `${actionId}r1`,
      revisionNo: 1,
      position: (plan.items.at(-1)?.position ?? 0) + 1,
      etag: `"${actionId}-1"`,
      state: 'planned',
      stateReason: null,
      step,
      sourcePriority,
      latestResult: null,
      updatedAt: new Date().toISOString(),
    })
    return json(
      {
        goalId,
        actionId,
        step,
        sourcePriority,
        planRevisionId: plan.revision,
        previousPlanRevisionId,
        state: 'planned',
      },
      201,
    )
  })
}
