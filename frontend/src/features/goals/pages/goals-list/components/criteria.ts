import type { CriterionSelections, GoalCriterion } from '@/api/generated/uc01-goals'

export function sameCriterion(a: GoalCriterion, b: GoalCriterion) {
  return a.scope === b.scope && a.criterionId === b.criterionId
}

export function selections(pins: GoalCriterion[]): CriterionSelections {
  return pins.map(({ criterionVersionId, role }) => ({ criterionVersionId, role }))
}

export function samePins(a: GoalCriterion[], b: GoalCriterion[]) {
  return (
    a.length === b.length &&
    a.every((pin) =>
      b.some(
        (other) => other.criterionVersionId === pin.criterionVersionId && other.role === pin.role,
      ),
    )
  )
}

// Reapply only locally edited identities, preserving unrelated changes from another tab.
export function mergePins(base: GoalCriterion[], draft: GoalCriterion[], latest: GoalCriterion[]) {
  const changed = [...base, ...draft].filter(
    (pin) =>
      !samePins(
        base.filter((c) => sameCriterion(c, pin)),
        draft.filter((c) => sameCriterion(c, pin)),
      ),
  )
  const touched = (pin: GoalCriterion) => changed.some((c) => sameCriterion(c, pin))
  return [...latest.filter((pin) => !touched(pin)), ...draft.filter(touched)]
}
