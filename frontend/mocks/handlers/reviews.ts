import { z } from 'zod'
import type { HistoryEvent, Resume, Review } from '../../src/api/generated/uc06-reviews'
import type { DB } from '../db/create-db'
import { accessible, results } from './assessments'
import { logEvent } from './events'
import { getPlan } from './planning'
import { receipt } from './receipt'
import { json, problem } from './responses'

const id = z.string().regex(/^[A-Za-z0-9_-]+$/)
const text = z.string().trim().min(1).nullable()
const schema = z.strictObject({
  expectedPlanRevisionId: id.nullable(),
  actionId: id.nullable(),
  resultIds: z
    .array(id)
    .refine((ids) => new Set(ids).size === ids.length)
    .transform((ids) => ids.sort()),
  observation: z.enum(['not_started', 'in_progress', 'blocked', 'paused', 'skipped', 'completed']),
  reflection: text,
  obstacles: text,
  evidenceRevisionId: id.nullable(),
  nextChoice: z.enum(['keep_plan', 'revise_plan', 'clarify', 'pause', 'reassess']),
  nextReason: text,
})
function permitted(
  db: DB,
  goalId: string,
  r: Pick<Review, 'actionId' | 'resultIds' | 'evidenceRevisionId'>,
) {
  const action = getPlan(db, goalId).items.find((a) => a.id === r.actionId)
  const known = action
    ? (db.actionResults.get(action.id) ?? (action.latestResult ? [action.latestResult] : []))
    : []
  return (
    (!r.actionId || !!action) &&
    (!r.evidenceRevisionId || accessible(db, goalId, [r.evidenceRevisionId])) &&
    r.resultIds.every((id) =>
      known.some(
        (result) =>
          result.id === id &&
          (!result.evidenceRevisionId || accessible(db, goalId, [result.evidenceRevisionId])),
      ),
    )
  )
}
export async function reviews(db: DB, req: Request, goalId: string, op: string) {
  const goal = db.goals.find((g) => g.goal.id === goalId)?.goal
  if (!goal) return problem(404)
  const plan = getPlan(db, goalId)
  if (op === 'createGoalReview') {
    const parsed = schema.safeParse(await req.json().catch(() => null))
    if (!parsed.success) return problem(422, 'invalid_review')
    const { expectedPlanRevisionId, ...input } = parsed.data
    if (!permitted(db, goalId, input)) return problem(422, 'invalid_review')
    return receipt(db, req, op, goalId, parsed.data, () => {
      if (expectedPlanRevisionId !== plan.revision) return problem(409, 'plan_changed')
      const value: Review = {
        ...input,
        id: `rv${++db.next}`,
        goalId,
        planRevisionId: plan.revision,
        createdAt: new Date().toISOString(),
      }
      db.reviews.unshift(value)
      logEvent(db, goalId, 'review', value.id, 'Đã ghi tổng kết')
      return json(value, 201)
    })
  }
  const all = db.reviews.filter((r) => r.goalId === goalId)
  const visible = all.filter((r) => permitted(db, goalId, r))
  const latestReview = visible[0] ?? null
  if (op === 'getGoalResume') {
    const a =
      plan.items.find((a) => a.state === 'in_progress') ??
      plan.items.find((a) => a.state !== 'completed' && a.state !== 'skipped')
    const response: Resume = {
      goalId,
      goalRevisionId: goal.revisionId,
      criterionVersionIds: goal.criteria.map((c) => c.criterionVersionId),
      priorityId: plan.priorities.at(-1)?.id ?? null,
      planRevisionId: plan.revision,
      action:
        a && a.state !== 'completed' && a.state !== 'skipped'
          ? { actionId: a.id, revisionId: a.revisionId, task: a.step.task, state: a.state }
          : null,
      latestReview,
      draft: null,
      hasRedactions: visible.length !== all.length,
      nextStep: {
        choice: latestReview?.nextChoice ?? 'keep_plan',
        reason: latestReview?.nextReason ?? 'Xem lại công việc đã lưu.',
        basisReviewId: latestReview?.id ?? null,
      },
    }
    return json(response)
  }
  const events: HistoryEvent[] = (db.events.get(goalId) ?? []).map((e) =>
    e.kind === 'review' && !visible.some((r) => r.id === e.reviewId)
      ? { kind: 'redacted', eventId: e.eventId, occurredAt: e.occurredAt }
      : e,
  )
  for (const e of db.evidence.filter((e) => e.goalId === goalId))
    for (const r of e.items)
      events.push({
        kind: 'evidence',
        resourceId: r.revisionId,
        eventId: `source-${r.revisionId}`,
        occurredAt: r.createdAt,
        summary: `Minh chứng · Bản ${r.revisionNo}`,
        planRevisionId: null,
        reviewId: null,
        comparison: 'not_applicable',
      })
  const assessments = results(db, goalId)
  for (const [i, a] of assessments.entries()) {
    const prev = assessments[i + 1]
    const versions = (row: typeof a) =>
      row.criteria
        .map((c) => c.criterionVersionId)
        .sort()
        .join(',')
    events.push({
      kind: 'assessment',
      resourceId: a.assessmentId,
      eventId: `assessment-${a.assessmentId}`,
      occurredAt: a.createdAt,
      summary: `Đánh giá ${a.assessmentId}`,
      planRevisionId: null,
      reviewId: null,
      comparison: !prev
        ? 'not_applicable'
        : versions(a) !== versions(prev)
          ? 'criterion_changed'
          : a.methodVersion !== prev.methodVersion
            ? 'method_changed'
            : a.goalRevisionId !== prev.goalRevisionId ||
                a.evidenceRevisionIds.join() !== prev.evidenceRevisionIds.join() ||
                a.mappingDecisionIds.join() !== prev.mappingDecisionIds.join()
              ? 'scope_changed'
              : 'comparable',
    })
  }
  events.sort((a, b) => b.occurredAt.localeCompare(a.occurredAt))
  const params = new URL(req.url).searchParams
  const cursor = params.get('cursor')
  const start = cursor ? events.findIndex((e) => `${goalId}:${e.eventId}` === cursor) + 1 : 0
  const limit = Number(params.get('limit') ?? 20)
  if ((cursor !== null && !start) || !Number.isInteger(limit) || limit < 1 || limit > 100)
    return problem(400)
  const items = events.slice(start, start + limit)
  return json({
    items,
    nextCursor: start + limit < events.length ? `${goalId}:${items.at(-1)?.eventId}` : null,
  })
}
