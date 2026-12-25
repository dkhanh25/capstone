import { z } from 'zod'
import type { DB } from '../db/create-db'
import { results } from './assessments'
import { logEvent } from './events'
import { receipt } from './receipt'
import { json, problem } from './responses'

const schema = z.strictObject({
  reason: z.string().trim().min(1),
  reviewTarget: z.enum(['mapping', 'evidence']),
})
export async function dispute(db: DB, req: Request, id: string) {
  const parsed = schema.safeParse(await req.json().catch(() => null))
  const goalId = [...db.runs.values()].find((r) => r.snapshot?.assessmentId === id)?.goalId
  const item = goalId && results(db, goalId).find((a) => a.assessmentId === id)
  if (!goalId || !item) return problem(404)
  if (!parsed.success) return problem(422, 'invalid_dispute')
  return receipt(db, req, 'recordAssessmentDispute', id, parsed.data, () => {
    const { reason, reviewTarget: target } = parsed.data
    const decisions = target === 'mapping' ? item.mappingDecisionIds : []
    const mappingProposalIds = [...db.mappings.values()].flatMap((m) =>
      m.decisions.filter((d) => decisions.includes(d.decisionId)).map((d) => d.proposalId),
    )
    if (target === 'mapping' && !mappingProposalIds.length)
      return problem(422, 'mapping_review_unavailable')
    const value = {
      id: `dispute${++db.next}`,
      assessmentId: id,
      reason,
      createdAt: new Date().toISOString(),
      review: {
        target,
        goalId,
        goalRevisionId: item.goalRevisionId,
        evidenceRevisionIds: item.evidenceRevisionIds,
        criterionVersionIds: item.criteria.map((c) => c.criterionVersionId),
        mappingProposalIds,
        mappingDecisionIds: decisions,
      },
    }
    logEvent(db, goalId, 'dispute', value.id, 'Ghi nhận phản hồi đánh giá')
    db.disputes.set(value.id, value)
    return json(value, 201)
  })
}
