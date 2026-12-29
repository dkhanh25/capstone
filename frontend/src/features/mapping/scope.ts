import type { GoalCriterion } from '@/api/generated/uc01-goals'
import type { EvidenceRevision } from '@/api/generated/uc02-evidence'
import type { Association, Target } from '@/api/generated/uc03-mapping'
import { listPublishedCriteria } from '@/api/generated/uc07-catalog'
import { listPersonalCriterionVersions } from '@/api/generated/uc11-personal-criteria'

export { useIntent } from '@/lib/use-intent'

export type Scope = {
  id: string
  goalRevisionId: string
  sources: EvidenceRevision[]
  conditions: { criterionVersionId: string; conditionRef: string; title: string; label: string }[]
}
export async function conditionsFor(pin: GoalCriterion): Promise<Scope['conditions']> {
  let cursor: string | undefined
  const seen = new Set<string>()
  do {
    const params = { cursor, limit: 100 }
    const page =
      pin.scope === 'shared'
        ? await listPublishedCriteria(params)
        : await listPersonalCriterionVersions(pin.criterionId, params)
    for (const row of page.items) {
      const version = 'content' in row ? row.criterionVersionId : row.versionId
      if (version !== pin.criterionVersionId) continue
      const conditions: { ref: string; text: string; title?: string }[] =
        'content' in row ? row.content.conditions : row.conditions
      return conditions.map((c) => ({
        criterionVersionId: version,
        conditionRef: c.ref,
        title: c.title ?? c.text,
        label: [
          pin.scope === 'personal' ? 'Cá nhân' : 'Chung',
          pin.title,
          pin.versionLabel,
          c.ref,
          c.text,
        ].join(' · '),
      }))
    }
    cursor = page.nextCursor ?? undefined
    if (!cursor || seen.has(cursor)) break
    seen.add(cursor)
  } while (cursor)
  throw new Error('Unavailable criterion')
}
export function condition(scope: Scope, t: Target) {
  return scope.conditions.find(
    (c) => c.criterionVersionId === t.criterionVersionId && c.conditionRef === t.conditionRef,
  )
}
export function passage(scope: Scope, t: Target) {
  const source = scope.sources.find((s) => s.revisionId === t.evidenceRevisionId)
  if (!source || !condition(scope, t)) return
  const chars = Array.from(source.text)
  if (
    !Number.isInteger(t.start) ||
    !Number.isInteger(t.end) ||
    t.start < 0 ||
    t.start >= t.end ||
    t.end > chars.length
  )
    return
  const excerpt = chars.slice(t.start, t.end).join('')
  if (excerpt.trim()) return excerpt
}
export function valid(scope: Scope, a: Association) {
  return !!a.excerpt && passage(scope, a) === a.excerpt
}
