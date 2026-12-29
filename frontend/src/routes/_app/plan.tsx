import { createFileRoute } from '@tanstack/react-router'
import { PlanPage, planSearch } from '@/features/actions'
export const Route = createFileRoute('/_app/plan')({
  validateSearch: planSearch,
  component: PlanRoute,
})
function PlanRoute() {
  const search = Route.useSearch()
  return (
    <PlanPage
      key={search.goalId}
      goalId={search.goalId}
      record={search.record}
      intent={search.intent}
      stepId={search.stepId}
    />
  )
}
