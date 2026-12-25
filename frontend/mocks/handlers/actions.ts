import { z } from 'zod'
import type { Action, ActionState, TransitionAction } from '../../src/api/generated/uc05-actions'
import type { DB } from '../db/create-db'
import { logEvent } from './events'
import { getPlan } from './planning'
import { receipt } from './receipt'
import { json, problem } from './responses'

const text = z.string().trim().min(1)
const patch = z
  .strictObject({
    task: text,
    expectedOutput: text,
    completionCondition: text,
    estimatedMinutes: z.number().int().positive(),
  })
  .partial()
  .refine((v) => Object.keys(v).length > 0)
const result = z
  .strictObject({ note: text.optional(), evidenceRevisionId: text.optional() })
  .refine((v) => v.note || v.evidenceRevisionId)
const event = z.union([
  z.strictObject({ event: z.enum(['start', 'pause', 'resume', 'continue', 'reopen']) }),
  z.strictObject({ event: z.literal('block'), reason: text }),
  z.strictObject({ event: z.literal('skip'), reason: text.optional() }),
  z.strictObject({ event: z.literal('complete'), result }),
  z.strictObject({ event: z.literal('complete'), resultId: text }),
])
const allowed: Record<ActionState, Partial<Record<TransitionAction['event'], ActionState>>> = {
  planned: { start: 'in_progress', pause: 'paused', complete: 'completed', skip: 'skipped' },
  in_progress: { block: 'blocked', pause: 'paused', complete: 'completed' },
  blocked: { continue: 'in_progress', pause: 'paused' },
  paused: { resume: 'planned' },
  skipped: { reopen: 'planned' },
  completed: { reopen: 'planned' },
}
function record(db: DB, a: Action, data: z.infer<typeof result>) {
  const value = {
    id: `ar${++db.next}`,
    actionRevisionId: a.revisionId,
    note: data.note ?? null,
    evidenceRevisionId: data.evidenceRevisionId ?? null,
    recordedAt: new Date().toISOString(),
  }
  const prior = db.actionResults.get(a.id) ?? (a.latestResult ? [a.latestResult] : [])
  db.actionResults.set(a.id, [...prior, value])
  a.latestResult = value
  return value
}
export async function actionWrite(db: DB, req: Request, id: string, op: string) {
  const goal = db.goals.find((g) => getPlan(db, g.goal.id).items.some((a) => a.id === id))?.goal
  if (!goal) return problem(404)
  const goalId = goal.id
  const plan = getPlan(db, goalId)
  const a = plan.items.find((a) => a.id === id)
  if (!a) return problem(404)
  const tag = req.headers.get('if-match')
  if (!tag || !/^"[a-zA-Z0-9._:-]+"$/.test(tag)) return problem(400)
  if (req.headers.get('content-type')?.split(';')[0] !== 'application/json')
    return problem(415, 'unsupported_media_type')
  const body: unknown = await req.json().catch(() => null)
  function accessible(er?: string) {
    return (
      !er ||
      db.evidence.some((e) => e.goalId === goalId && e.items.some((r) => r.revisionId === er))
    )
  }
  function touch(row: Action) {
    row.etag = `"${id}-${++db.next}"`
    row.updatedAt = new Date().toISOString()
  }
  if (op === 'recordActionResult') {
    const parsed = result.safeParse(body)
    if (!parsed.success) return problem(422, 'result_required')
    if (!accessible(parsed.data.evidenceRevisionId)) return problem(404)
    return receipt(db, req, op, id, [tag, parsed.data], () => {
      if (tag !== a.etag) return problem(412)
      if (!['planned', 'in_progress', 'blocked'].includes(a.state))
        return problem(409, 'invalid_transition')
      const saved = record(db, a, parsed.data)
      logEvent(db, goalId, 'action_result', saved.id, 'Ghi kết quả của bước')
      touch(a)
      return json(saved, 201, { ETag: a.etag })
    })
  }
  if (tag !== a.etag) return problem(412)
  if (op === 'updateAction') {
    const parsed = patch.safeParse(body)
    if (!parsed.success) return problem(422, 'invalid_plan_step')
    a.step = { ...a.step, ...parsed.data }
    a.revisionNo++
    a.revisionId = `${id}r${a.revisionNo}`
    plan.revision = `plan-r${++db.next}`
  } else {
    const parsed = event.safeParse(body)
    if (!parsed.success)
      return problem(
        422,
        (body as { event?: string } | null)?.event === 'complete'
          ? 'result_required'
          : 'invalid_input',
      )
    const t = parsed.data
    const next = allowed[a.state][t.event]
    if (!next) return problem(409, 'invalid_transition')
    if (t.event === 'complete') {
      if ('result' in t) {
        if (!accessible(t.result.evidenceRevisionId)) return problem(404)
        const result = record(db, a, t.result)
        logEvent(db, goalId, 'action_result', result.id, 'Ghi kết quả khi hoàn thành')
      } else {
        const prior = (db.actionResults.get(id) ?? (a.latestResult ? [a.latestResult] : [])).find(
          (r) => r.id === t.resultId,
        )
        if (!prior || !accessible(prior.evidenceRevisionId ?? undefined)) return problem(404)
        if (prior.actionRevisionId !== a.revisionId) return problem(422, 'result_required')
      }
    }
    if (t.event === 'pause') db.paused.set(id, { state: a.state, reason: a.stateReason })
    const origin = t.event === 'resume' ? db.paused.get(id) : undefined
    a.state = origin?.state ?? next
    a.stateReason = origin?.reason ?? ('reason' in t ? (t.reason ?? null) : null)
  }
  touch(a)
  if (op === 'updateAction')
    logEvent(db, goalId, 'plan_revision', plan.revision ?? id, 'Chỉnh sửa nội dung bước')
  else logEvent(db, goalId, 'action_transition', id, `Đổi trạng thái bước ${a.position}`)
  return json({ goalId, planRevisionId: plan.revision, action: a }, 200, { ETag: a.etag })
}
