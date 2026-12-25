import { z } from 'zod'
import { scenarios } from '../../../contracts/uc03-mapping/fixture.json'
import type { CreateMappingRun, MappingRunStatus } from '../../src/api/generated/assessment'
import type { Decision, Proposal, Target } from '../../src/api/generated/uc03-mapping'
import type { Config, DB } from '../db/create-db'
import { json, problem } from './responses'

export type MappingJob = {
  id: string
  goalId: string
  scope: CreateMappingRun
  created: number
  deadlineAt: string
  outcome: Config['outcome']
  proposals: Proposal[]
  decisions: Decision[]
}
const identifier = z.string().regex(/^[a-zA-Z0-9_-]+$/)
const ids = z
  .array(identifier)
  .min(1)
  .refine((v) => new Set(v).size === v.length)
  .transform((v) => v.sort())
const input = z.strictObject({
  taskKind: z.literal('mapping'),
  goalRevisionId: identifier,
  evidenceRevisionIds: ids,
  criterionVersionIds: ids,
})
const target = z.strictObject({
  criterionVersionId: identifier,
  conditionRef: identifier,
  evidenceRevisionId: identifier,
  start: z.number().int().min(0),
  end: z.number().int().positive(),
})
const decision = z
  .strictObject({
    expectedDecisionId: identifier.nullable(),
    choice: z.enum(['confirm', 'reject', 'correct']),
    reason: z.string().trim().min(1).nullable(),
    correction: target.nullable(),
  })
  .refine((v) => (v.choice === 'correct') === (v.correction !== null))
function revision(db: DB, goalId: string, id: string) {
  return db.evidence.find((e) => e.goalId === goalId && e.items.some((r) => r.revisionId === id))
}
function receipt(
  db: DB,
  req: Request,
  name: string,
  id: string,
  body: unknown,
  write: () => Response,
) {
  const key = req.headers.get('idempotency-key')
  if (!key || !/^[a-zA-Z0-9._:-]{1,128}$/.test(key)) return problem(400)
  if (req.headers.get('content-type')?.split(';')[0]?.trim().toLowerCase() !== 'application/json')
    return problem(415, 'unsupported_media_type')
  const hash = JSON.stringify([id, body])
  const prior = db.receipts.get(`${name}:${key}`)
  if (prior) return prior.hash === hash ? prior.response.clone() : problem(409)
  const response = write()
  if (response.ok) db.receipts.set(`${name}:${key}`, { hash, response: response.clone() })
  return response
}
export function admitMapping(db: DB, req: Request, goalId: string, body: unknown) {
  const parsed = input.safeParse(body)
  if (!parsed.success) return problem(400)
  const scope = parsed.data
  const goal = db.goals.find((row) => row.goal.id === goalId)?.goal
  if (!goal || scope.evidenceRevisionIds.some((id) => !revision(db, goalId, id)))
    return problem(404)
  return receipt(db, req, 'createAssessmentRun', goalId, scope, () => {
    if (
      scope.goalRevisionId !== goal.revisionId ||
      scope.criterionVersionIds.some(
        (id) => !goal.criteria.some((c) => c.criterionVersionId === id),
      )
    )
      return problem(400)
    const id = `rm${++db.next}`
    const deadlineAt = new Date(Date.now() + 120000).toISOString()
    const outcome = db.settings.outcome
    // Only propose fixture passages that occur verbatim in an authorized revision.
    const proposals: Proposal[] = scenarios.list.response.body.items
      .filter(({ original: o }) => {
        const text = revision(db, goalId, o.evidenceRevisionId)?.items.find(
          (r) => r.revisionId === o.evidenceRevisionId,
        )?.text
        return (
          outcome !== 'insufficient' &&
          scope.criterionVersionIds.includes(o.criterionVersionId) &&
          scope.evidenceRevisionIds.includes(o.evidenceRevisionId) &&
          text &&
          Array.from(text).slice(o.start, o.end).join('') === o.excerpt
        )
      })
      .map((p) => ({ ...p, proposalId: `${id}_${p.proposalId}`, latestDecision: null }))
    db.mappings.set(id, {
      id,
      goalId,
      scope,
      deadlineAt,
      created: Date.now(),
      outcome,
      proposals,
      decisions: [],
    })
    const { taskKind: _, ...acceptedScope } = scope
    return json({ id, state: 'pending', acceptedScope, deadlineAt }, 202, {
      Location: `/api/v1/inference-runs/${id}`,
    })
  })
}
function status(job: MappingJob): MappingRunStatus {
  const { id, deadlineAt, outcome, created } = job
  const base = { id, deadlineAt, taskKind: 'mapping' as const, resultRefs: [] }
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
function association(db: DB, job: MappingJob, t: Target) {
  const { criterionVersionId: cv, evidenceRevisionId: er, start, end, conditionRef } = t
  if (!job.scope.criterionVersionIds.includes(cv) || !job.scope.evidenceRevisionIds.includes(er))
    return
  const conditions =
    db.published.find((c) => c.criterionVersionId === cv)?.content.conditions ??
    db.personal.find((c) => c.versionId === cv)?.conditions
  if (!conditions?.some((c) => c.ref === conditionRef)) return
  const chars = Array.from(
    revision(db, job.goalId, er)?.items.find((r) => r.revisionId === er)?.text ?? '',
  )
  const excerpt = chars.slice(start, end).join('')
  if (end > chars.length || !excerpt.trim()) return
  return { ...t, excerpt }
}
export async function mapping(db: DB, req: Request, id: string, op: string) {
  const job =
    op === 'recordMappingDecision'
      ? [...db.mappings.values()].find((j) => j.proposals.some((p) => p.proposalId === id))
      : db.mappings.get(id)
  if (!job) return problem(404)
  const goal = db.goals.find((row) => row.goal.id === job.goalId)?.goal
  const scope = job.scope
  if (!goal || scope.evidenceRevisionIds.some((er) => !revision(db, job.goalId, er)))
    return problem(404)
  if (op === 'cancelInferenceRun' && status(job).state === 'pending') job.outcome = 'canceled'
  if (op === 'getAssessmentRun' || op === 'cancelInferenceRun') return json(status(job))
  if (status(job).state !== 'succeeded') return problem(409, 'mapping_not_ready')
  const historical = () =>
    job.outcome === 'historical' ||
    goal.revisionId !== scope.goalRevisionId ||
    scope.evidenceRevisionIds.some(
      (er) => revision(db, job.goalId, er)?.items[0]?.revisionId !== er,
    )
  if (op === 'listMappingProposals') {
    const params = new URL(req.url).searchParams
    const start = params.get('cursor') ?? '0',
      limit = params.get('limit') ?? '20'
    if (
      !/^\d+$/.test(start) ||
      !/^\d+$/.test(limit) ||
      Number(start) > job.proposals.length ||
      Number(limit) < 1 ||
      Number(limit) > 100
    )
      return problem(400)
    const end = Number(start) + Number(limit)
    return json({
      runId: id,
      goalRevisionId: scope.goalRevisionId,
      methodVersion: scenarios.list.response.body.methodVersion,
      currentness: historical() ? 'historical' : 'current',
      items: job.proposals.slice(Number(start), end),
      nextCursor: end < job.proposals.length ? String(end) : null,
      noAssociationReason: job.proposals.length
        ? null
        : 'Chưa tìm thấy đoạn phù hợp với điều kiện đã chọn.',
    })
  }
  const proposal = job.proposals.find((p) => p.proposalId === id)
  if (!proposal) return problem(404)
  const parsed = decision.safeParse(await req.json().catch(() => null))
  if (!parsed.success) return problem(422, 'invalid_input')
  return receipt(db, req, op, id, parsed.data, () => {
    if (historical()) return problem(409, 'mapping_stale')
    const { expectedDecisionId, choice, reason, correction } = parsed.data
    if ((proposal.latestDecision?.decisionId ?? null) !== expectedDecisionId)
      return problem(409, 'decision_changed')
    const link = correction ? association(db, job, correction) : proposal.original
    if (!link) return problem(422, 'invalid_mapping')
    const value: Decision = {
      decisionId: `md${++db.next}`,
      proposalId: id,
      choice,
      reason,
      association: choice === 'reject' ? null : link,
      createdAt: new Date().toISOString(),
    }
    proposal.latestDecision = value
    job.decisions.push(value)
    return json(value, 201)
  })
}
