import { z } from 'zod'
import type {
  EvidenceRevision,
  EvidenceSummary,
  SourceKind,
} from '../../src/api/generated/uc02-evidence'
import type { DB, EvidenceRow } from '../db/create-db'
import { json, problem } from './responses'

const sourceKinds = z.enum([
  'project',
  'coursework',
  'practice',
  'note',
  'task_response',
  'reflection',
  'reported_opinion',
] as const satisfies SourceKind[])
const text = z.string().trim().min(1)
const content = z.strictObject({
  title: text,
  text: z.string().refine((v) => v.trim().length > 0 && Array.from(v).length <= 20000),
  contribution: text.nullable(),
  sourceRef: text.nullable(),
  referenceUrl: z
    .string()
    .regex(/^https:\/\/\S+$/)
    .refine((v) => Array.from(v).length <= 2048)
    .nullable(),
  observedAt: z.iso
    .date()
    .refine((v) => v <= new Date(Date.now() + 14 * 3600000).toISOString().slice(0, 10))
    .nullable(),
})
const input = content.extend({ sourceKind: sourceKinds })
function page<T>(items: T[], params: URLSearchParams) {
  const offset = params.get('cursor') ?? '0'
  const count = params.get('limit') ?? '20'
  if (
    !/^\d+$/.test(offset) ||
    Number(offset) > items.length ||
    !/^\d+$/.test(count) ||
    Number(count) < 1 ||
    Number(count) > 100
  )
    return
  const end = Number(offset) + Number(count)
  return {
    items: items.slice(Number(offset), end),
    nextCursor: end < items.length ? String(end) : null,
  }
}
function saved(row: EvidenceRow, status: number) {
  const { id, sourceKind, etag, items } = row
  return json({ id, sourceKind, etag, current: items[0] }, status, { ETag: etag })
}
export async function evidence(db: DB, req: Request, id: string) {
  const url = new URL(req.url)
  const byGoal = url.pathname.endsWith('/evidence')
  const goal = byGoal ? db.goals.find((g) => g.goal.id === id) : undefined
  const row = byGoal ? undefined : db.evidence.find((e) => e.id === id)
  const current = row?.items[0]
  if (!goal && (!row || !current)) return problem(404)
  if (req.method === 'GET') {
    if (row && current) {
      const data = page(row.items, url.searchParams)
      return data
        ? json({
            id,
            sourceKind: row.sourceKind,
            etag: row.etag,
            currentRevisionId: current.revisionId,
            ...data,
          })
        : problem(400)
    }
    const kind = url.searchParams.get('sourceKind')
    const used = url.searchParams.get('inUse')
    if (
      (kind !== null && !sourceKinds.safeParse(kind).success) ||
      (used !== null && !['true', 'false'].includes(used))
    )
      return problem(400)
    const items: EvidenceSummary[] = []
    for (const e of db.evidence) {
      const r = e.items[0]
      if (
        !r ||
        e.goalId !== id ||
        (kind && kind !== e.sourceKind) ||
        (used && String(e.inUse) !== used)
      )
        continue
      items.push({
        id: e.id,
        sourceKind: e.sourceKind,
        etag: e.etag,
        revisionId: r.revisionId,
        revisionNo: r.revisionNo,
        title: r.title,
        inUse: e.inUse,
        updatedAt: r.createdAt,
      })
    }
    const data = page(items, url.searchParams)
    return data ? json(data) : problem(400)
  }
  if (req.headers.get('content-type')?.split(';')[0]?.trim().toLowerCase() !== 'application/json')
    return problem(415, 'unsupported_media_type')
  const key = req.headers.get('idempotency-key')
  if (goal && (!key || !/^[A-Za-z0-9._:-]{1,128}$/.test(key))) return problem(400)
  if (row) {
    const tag = req.headers.get('if-match')
    if (!tag || !/^"[A-Za-z0-9._:-]+"$/.test(tag)) return problem(400)
    if (tag !== row.etag) return problem(412)
  }
  const body = await req.json().catch(() => undefined)
  if (body === undefined) return problem(400)
  const parsed = (goal ? input : content.partial()).safeParse(body)
  if (!parsed.success || !Object.keys(parsed.data).length) {
    const field = String(parsed.error?.issues[0]?.path[0] ?? 'title')
    return problem(
      422,
      ['referenceUrl', 'observedAt', 'sourceRef'].includes(field)
        ? 'invalid_provenance'
        : 'invalid_input',
      field,
    )
  }
  const now = new Date().toISOString()
  if (goal) {
    const data = input.parse(parsed.data)
    const receiptKey = `createEvidence:${key}`
    const hash = JSON.stringify([id, data])
    const receipt = db.receipts.get(receiptKey)
    if (receipt) return hash === receipt.hash ? receipt.response.clone() : problem(409)
    const { sourceKind, ...values } = data
    const next = ++db.next
    const item: EvidenceRow = {
      goalId: id,
      id: `e${next}`,
      sourceKind,
      etag: `"e${next}-1"`,
      inUse: false,
      items: [{ ...values, revisionId: `er${next}`, revisionNo: 1, createdAt: now }],
    }
    db.evidence.unshift(item)
    goal.evidenceCount++
    const response = saved(item, 201)
    db.receipts.set(receiptKey, { hash, response: response.clone() })
    return response
  }
  if (!row || !current) return problem(404)
  const revision: EvidenceRevision = {
    ...current,
    ...parsed.data,
    revisionId: `er${++db.next}`,
    revisionNo: current.revisionNo + 1,
    createdAt: now,
  }
  for (const run of db.runs.values()) {
    if (run.evidenceRevisionIds?.includes(current.revisionId) && run.outcome === 'partial')
      run.outcome = 'historical'
  }
  row.items.unshift(revision)
  row.etag = `"${id}-${revision.revisionNo}"`
  row.inUse = false
  db.evidence = [row, ...db.evidence.filter((e) => e !== row)]
  return saved(row, 200)
}
