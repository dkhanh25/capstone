import type { HistoryEvent } from '../../src/api/generated/uc06-reviews'
import type { DB } from '../db/create-db'
export function logEvent(
  db: DB,
  goalId: string,
  kind: Exclude<HistoryEvent['kind'], 'redacted'>,
  resourceId: string,
  summary: string,
) {
  const events = db.events.get(goalId) ?? []
  events.unshift({
    kind,
    resourceId,
    summary,
    eventId: crypto.randomUUID(),
    occurredAt: new Date().toISOString(),
    comparison: 'not_applicable',
    planRevisionId: db.plans.get(goalId)?.revision ?? null,
    reviewId: kind === 'review' ? resourceId : null,
  })
  db.events.set(goalId, events)
}
