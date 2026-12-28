import { createFileRoute } from '@tanstack/react-router'
import { GoalsPage, goalSearch } from '@/features/goals'
export const Route = createFileRoute('/_app/goals/')({
  validateSearch: goalSearch,
  component: GoalsRoute,
})
function GoalsRoute() {
  const navigate = Route.useNavigate()
  return (
    <GoalsPage
      search={Route.useSearch()}
      change={(search) => void navigate({ search, resetScroll: !search.goalId })}
    />
  )
}
