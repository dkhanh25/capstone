import { z } from 'zod'
import { scenarios } from '../../../contracts/uc05-progress/fixture.json'
import type { Feedback } from '../../src/api/generated/uc05-progress'
import type { DB } from '../db/create-db'
import { receipt } from './receipt'
import { json, problem } from './responses'

const seed = scenarios.feedback.response.body
const schema = z.strictObject({
  suggestionVersionId: z.string().min(1),
  expectedFeedbackId: z.string().min(1).nullable(),
  rating: z.enum(['useful', 'not_useful', 'withdrawn']),
  reason: z.string().trim().min(1).nullable(),
})
export async function feedback(db: DB, req: Request, id: string) {
  if (id !== seed.suggestionId || !db.goals.some((g) => g.goal.id === 'g1')) return problem(404)
  const input = schema.safeParse(await req.json().catch(() => null))
  if (!input.success) return problem(422, 'invalid_feedback')
  const { rating, reason, suggestionVersionId, expectedFeedbackId } = input.data
  if (rating === 'withdrawn' && reason !== null) return problem(422, 'invalid_feedback')
  return receipt(db, req, 'recordSuggestionFeedback', id, input.data, () => {
    if (suggestionVersionId !== seed.suggestionVersionId) return problem(409, 'suggestion_changed')
    if (expectedFeedbackId !== (db.feedback.get(id)?.id ?? null))
      return problem(409, 'feedback_changed')
    const base = {
      id: crypto.randomUUID(),
      createdAt: new Date().toISOString(),
      suggestionId: id,
      suggestionVersionId,
    }
    const value: Feedback =
      rating === 'withdrawn' ? { ...base, rating, reason: null } : { ...base, rating, reason }
    db.feedback.set(id, value)
    return json(value, 201)
  })
}
