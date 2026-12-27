import { z } from 'zod'
import type { CatalogVersion, CriterionContent } from '../../src/api/generated/uc07-catalog'
import type { DB } from '../db/create-db'
import { receipt } from './receipt'
import { json, problem } from './responses'

const text = z.string().trim().min(1)
const optional = text.nullable()
const content = z.strictObject({
  title: text,
  domain: optional,
  goalContext: optional,
  taskDepth: z.enum(['D1', 'D2', 'D3']).nullable(),
  acceptedEvidence: optional,
  inferenceLimits: optional,
  adaptationRationale: optional,
  prerequisites: z.array(text),
  optionalEnrichments: z.array(text),
  supportAnchors: z
    .strictObject({ supported: text, partial: text, insufficient: text, conflicting: text })
    .nullable(),
  conditions: z
    .array(z.strictObject({ ref: z.string().regex(/^[\w-]+$/), title: text, text }))
    .refine((list) => new Set(list.map((c) => c.ref)).size === list.length),
  examples: z.array(
    z.strictObject({ kind: z.enum(['sufficient', 'missing', 'conflicting']), text }),
  ),
  sources: z.array(
    z.strictObject({
      title: text,
      url: z
        .string()
        .regex(/^https:\/\/\S+$/)
        .nullable(),
      version: optional,
      accessedOn: z.iso.date().nullable(),
      locator: text,
      claim: z.enum(['source_backed', 'local_adaptation']),
      reuseStatus: text,
    }),
  ),
})
const create = z.strictObject({ versionLabel: z.string().regex(/^\d+(\.\d+)*$/), content })
const review = z.strictObject({
  outcome: z.enum(['approved', 'changes_requested']),
  note: text,
  reviewerRole: text,
})
export async function catalog(db: DB, req: Request, op: string, id?: string) {
  if (db.settings.role !== 'operator' || db.settings.session !== 'owner') return problem(403)
  const input = op === 'retireCriterionVersion' ? null : await req.json().catch(() => null)
  const now = new Date().toISOString()
  function store(value: CatalogVersion, status = 200) {
    const ETag = `"${value.criterionVersionId}-${++db.next}"`
    db.versions.set(value.criterionVersionId, { value, ETag })
    return json(value, status, { ETag })
  }
  if (op === 'createCriterion' || op === 'createCriterionVersion') {
    return receipt(db, req, op, id ?? '', input, () => {
      const fresh = op === 'createCriterion'
      const parsed = (
        fresh ? create.extend({ code: z.string().regex(/^[A-Z][A-Z0-9-]{2,31}$/) }) : create
      ).safeParse(input)
      if (!parsed.success)
        return problem(422, 'invalid_criterion', parsed.error.issues[0]?.path.join('/'))
      const all = [...db.published, ...Array.from(db.versions.values(), (v) => v.value)]
      const code = fresh ? input.code : all.find((v) => v.criterionId === id)?.code
      if (!code) return problem(404)
      if (
        all.some((v) => v.code === code && (fresh || v.versionLabel === parsed.data.versionLabel))
      )
        return problem(409, 'catalog_identity_exists')
      return store(
        {
          ...parsed.data,
          code,
          criterionId: fresh ? crypto.randomUUID() : (id ?? ''),
          criterionVersionId: crypto.randomUUID(),
          status: 'draft',
          publishedAt: null,
          retiredAt: null,
          validReview: null,
        },
        201,
      )
    })
  }
  const entry = id && db.versions.get(id)
  if (!entry) return problem(404)
  const value = entry.value
  function write() {
    const match = req.headers.get('if-match')
    if (!match || !/^"[\w.:-]+"$/.test(match)) return problem(400)
    if (match !== entryTag) return problem(412)
    if (op === 'retireCriterionVersion') {
      if (value.status !== 'published') return problem(409, 'invalid_transition')
      db.retired.add(value.criterionVersionId)
      return store({ ...value, status: 'retired', retiredAt: now })
    }
    if (value.status !== 'draft') return problem(409, 'invalid_transition')
    if (op === 'updateCriterionDraft') {
      const parsed = z.strictObject({ content }).safeParse(input)
      if (!parsed.success)
        return problem(422, 'invalid_criterion', parsed.error.issues[0]?.path.join('/'))
      return store({ ...value, content: parsed.data.content, validReview: null })
    }
    if (op === 'reviewCriterionDraft') {
      const parsed = review.safeParse(input)
      if (!parsed.success) return problem(422, 'invalid_criterion')
      return store(
        {
          ...value,
          validReview: {
            ...parsed.data,
            id: crypto.randomUUID(),
            criterionVersionId: value.criterionVersionId,
            reviewerName: db.displayNames.owner,
            reviewedAt: now,
          },
        },
        201,
      )
    }
    if (value.validReview?.outcome !== 'approved' || input?.reviewId !== value.validReview.id)
      return problem(409, 'catalog_review_required')
    const missing = Object.entries(value.content).find(
      ([key, v]) =>
        v === null ||
        (['examples', 'conditions', 'sources'].includes(key) && Array.isArray(v) && !v.length),
    )
    if (missing) return problem(422, 'invalid_criterion', `content/${missing[0]}`)
    const { criterionId, criterionVersionId, code, versionLabel } = value
    db.published.unshift({
      criterionId,
      criterionVersionId,
      code,
      versionLabel,
      content: value.content as CriterionContent,
      publishedAt: now,
    })
    return store({ ...value, status: 'published', publishedAt: now })
  }
  const entryTag = entry.ETag
  return op === 'reviewCriterionDraft'
    ? receipt(db, req, op, id ?? '', [input, req.headers.get('if-match')], write)
    : write()
}
