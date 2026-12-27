import { z } from 'zod'
import type { DeletionPreview, DeletionTarget } from '../../src/api/generated/uc09-deletions'
import type { ExportStatus } from '../../src/api/generated/uc09-exports'
import type { DB } from '../db/create-db'
import { receipt } from './receipt'
import { json, problem } from './responses'

const idSchema = z.string().regex(/^[\w-]+$/)
const account = z.strictObject({ scope: z.literal('account') })
const exportSchema = z.union([
  account,
  z.strictObject({ scope: z.literal('goal'), goalId: idSchema }),
])
const targetSchema = z.union([
  account,
  z.strictObject({ scope: z.enum(['goal', 'evidence', 'personal_criterion']), targetId: idSchema }),
])
function dependency(db: DB, target: DeletionTarget) {
  const key = 'targetId' in target ? target.targetId : null
  if (target.scope === 'goal' && !db.goals.some((r) => r.goal.id === key)) return
  if (target.scope === 'evidence' && !db.evidence.some((r) => r.id === key)) return
  if (target.scope === 'personal_criterion' && !db.personal.some((r) => r.id === key)) return
  return JSON.stringify([
    db.goals.map((r) => [r.goal.id, r.version]),
    db.evidence.map((r) => r.etag),
    db.personal.map((r) => r.versionId),
    [...db.reminders.values()].map((r) => r.scheduleVersion),
    db.next,
  ])
}
function remove(db: DB, target: DeletionTarget) {
  const account = target.scope === 'account'
  const id = target.scope === 'account' ? null : target.targetId
  const goals = db.goals.filter(
    (g) =>
      account ||
      (target.scope === 'goal' && g.goal.id === id) ||
      (target.scope === 'personal_criterion' &&
        g.goal.criteria.some((c) => c.criterionId === id)) ||
      (target.scope === 'evidence' &&
        db.evidence.some((e) => e.id === id && e.goalId === g.goal.id)),
  )
  for (const g of goals) {
    const goalId = g.goal.id
    if (goalId === 'g1') db.feedback.clear()
    for (const [run, info] of db.runs) if (info.goalId === goalId) db.runs.delete(run)
    if (account || target.scope === 'goal') {
      db.plans.delete(goalId)
      db.events.delete(goalId)
      db.reviews = db.reviews.filter((v) => v.goalId !== goalId)
    }
    if (target.scope === 'evidence') g.evidenceCount = Math.max(0, g.evidenceCount - 1)
    if (target.scope === 'personal_criterion')
      g.goal.criteria = g.goal.criteria.filter((c) => c.criterionId !== id)
    if (account || target.scope === 'goal') db.reminders.delete(goalId)
  }
  if (account || target.scope === 'goal')
    db.goals = db.goals.filter((g) => !account && g.goal.id !== id)
  if (account || target.scope === 'personal_criterion')
    db.personal = db.personal.filter((p) => !account && p.id !== id)
  db.evidence = db.evidence.filter(
    (e) =>
      !account &&
      !(target.scope === 'goal' && e.goalId === id) &&
      !(target.scope === 'evidence' && e.id === id),
  )
  for (const file of db.exports.values())
    if (account || !file.goalId || goals.some((g) => g.goal.id === file.goalId)) {
      file.state = 'failed'
      file.reason = 'source_removed'
      file.expiresAt = null
    }
  db.receipts.clear()
  db.previews.clear()
  if (account) db.settings.session = 'expired'
}
export async function privacy(db: DB, req: Request, id: string | undefined, op: string) {
  const session = db.settings.session
  if (op === 'getDeletionStatus' && id) {
    const state = db.deletions.get(id)
    if (state?.receipt) {
      if (req.headers.get('authorization') !== `Bearer ${state.receipt}`) return problem(401)
    } else if (session === 'expired') return problem(401)
    else if (session !== 'owner' || !state) return problem(404)
    return json({ id, state: Date.now() - state.at < 900 ? 'processing' : 'deleted' })
  }
  if (session === 'expired') return problem(401)
  if (session !== 'owner') return problem(404)
  if (id) {
    const file = db.exports.get(id)
    if (!file) return problem(404)
    if (file.state === 'pending' && Date.now() - Date.parse(file.createdAt) > 800) {
      file.state = 'ready'
      file.expiresAt = new Date(Date.parse(file.createdAt) + 86400000).toISOString()
    }
    if (file.expiresAt && Date.parse(file.expiresAt) <= Date.now()) file.state = 'expired'
    if (op === 'getExport') return json(file)
    if (file.reason === 'source_removed') return problem(410, 'export_withdrawn')
    if (file.state === 'expired') return problem(410, 'export_expired')
    if (file.state !== 'ready') return problem(409, 'export_not_ready')
    return json(
      {
        schemaVersion: 1,
        exportId: id,
        scope: file.scope,
        generatedAt: file.createdAt,
        summary: 'Dữ liệu mô phỏng của bạn.',
      },
      200,
      { 'Content-Disposition': 'attachment; filename="eterate.json"' },
    )
  }
  const input = await req.json().catch(() => null)
  return receipt(db, req, op, 'owner', input, () => {
    if (op === 'createExport') {
      const parsed = exportSchema.safeParse(input)
      if (!parsed.success) return problem(422, 'invalid_input')
      const goalId = parsed.data.scope === 'goal' ? parsed.data.goalId : null
      if (goalId && !db.goals.some((g) => g.goal.id === goalId)) return problem(404)
      const file: ExportStatus = {
        id: crypto.randomUUID(),
        goalId,
        scope: parsed.data.scope,
        state: 'pending',
        createdAt: new Date().toISOString(),
        expiresAt: null,
        reason: null,
      }
      db.exports.set(file.id, file)
      return json(file, 202, { Location: `/api/v1/exports/${file.id}` })
    }
    if (op === 'previewDeletion') {
      const parsed = targetSchema.safeParse(input)
      if (!parsed.success) return problem(422, 'invalid_scope')
      const target = parsed.data
      const stamp = dependency(db, target)
      if (!stamp) return problem(404)
      const value: DeletionPreview = {
        previewId: crypto.randomUUID(),
        requestId: crypto.randomUUID(),
        target,
        expiresAt: new Date(Date.now() + 900000).toISOString(),
        retentionNotice:
          'Dữ liệu đang dùng được xóa trong 24 giờ. Bản sao lưu được giữ tối đa 7 ngày. Nhà cung cấp áp dụng chính sách lưu trữ riêng.',
        statusReceipt: target.scope === 'account' ? crypto.randomUUID() : null,
        affected: [
          ...(target.scope === 'account'
            ? (['account', 'goals', 'criteria', 'evidence', 'reminders'] as const)
            : target.scope === 'goal'
              ? (['goals', 'evidence', 'reminders'] as const)
              : target.scope === 'evidence'
                ? (['evidence'] as const)
                : (['criteria'] as const)),
          'inference',
          'plans',
          'reviews',
          'exports',
        ],
      }
      db.previews.set(value.previewId, { value, stamp })
      return json(value)
    }
    const parsed = z
      .strictObject({ previewId: idSchema, confirmed: z.literal(true) })
      .safeParse(input)
    if (!parsed.success) return problem(422, 'confirmation_required')
    const saved = db.previews.get(parsed.data.previewId)
    if (
      !saved ||
      Date.parse(saved.value.expiresAt) <= Date.now() ||
      dependency(db, saved.value.target) !== saved.stamp
    )
      return problem(409, 'deletion_preview_changed')
    const { target, statusReceipt, requestId } = saved.value
    remove(db, target)
    db.deletions.set(requestId, { receipt: statusReceipt, at: Date.now() })
    return json({ id: requestId, state: 'processing' }, 202, {
      Location: `/api/v1/deletion-requests/${requestId}`,
    })
  })
}
