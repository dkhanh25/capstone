import type { CreatePlanRun, PlanAccepted } from '@/api/generated/assessment'
import { getGoal } from '@/api/generated/uc01-goals'
import { getPriorityOrder, type PrioritySelection } from '@/api/generated/uc04'
import { listGoalSuggestions, type Suggestion } from '@/api/generated/uc05-progress'

export type StepContext = {
  goalId: string
  revision: string
  priority: PrioritySelection
  base: string | null
}

export function planRequest({ revision, priority }: StepContext): CreatePlanRun {
  return {
    taskKind: 'plan',
    goalRevisionId: revision,
    focus: { type: 'priority', id: priority.id },
    availableMinutes: null,
  }
}

export function matchesScope(run: PlanAccepted, request: CreatePlanRun) {
  const scope = run.acceptedScope
  return (
    scope?.goalRevisionId === request.goalRevisionId &&
    scope.focus?.type === 'priority' &&
    scope.focus.id === request.focus.id &&
    Number.isSafeInteger(scope.minutes) &&
    scope.minutes > 0 &&
    !!run.id &&
    Number.isFinite(Date.parse(run.deadlineAt))
  )
}

export async function checkContext({ goalId, revision, priority, base }: StepContext) {
  const [goal, order] = await Promise.all([getGoal(goalId), getPriorityOrder(goalId)])
  const first = order.items[0]
  if (
    goal.id !== goalId ||
    goal.revisionId !== revision ||
    order.goalId !== goalId ||
    first?.id !== priority.id ||
    first.basis.gapId !== priority.basis.gapId ||
    first.basis.assessmentId !== priority.basis.assessmentId ||
    first.currentness !== 'current'
  )
    return 'priority_changed'
  if (order.basePlanRevisionId !== base) return 'plan_changed'
}

export async function findSuggestion(
  goalId: string,
  priority: PrioritySelection,
  runId: string,
  signal?: AbortSignal,
): Promise<Suggestion | undefined> {
  let cursor: string | undefined
  const seen = new Set<string>()
  do {
    const page = await listGoalSuggestions(goalId, { cursor, limit: 100 }, undefined, signal)
    if (page.goalId !== goalId) return
    const result = page.items.find((item) => item.runId === runId)
    if (result) {
      const basis = result.basis
      if (
        result.actionId === null &&
        result.versionId &&
        result.step.estimatedMinutes > 0 &&
        basis?.gapId === priority.basis.gapId &&
        basis.assessmentId === priority.basis.assessmentId &&
        basis.criterionVersionId === priority.basis.criterionVersionId &&
        basis.conditionRef === priority.basis.conditionRef
      )
        return result
      return
    }
    cursor = page.nextCursor ?? undefined
    if (cursor && seen.has(cursor)) throw Error('Repeated suggestion cursor')
    if (cursor) seen.add(cursor)
  } while (cursor)
}
