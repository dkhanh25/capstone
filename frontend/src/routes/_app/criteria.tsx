import { createFileRoute } from '@tanstack/react-router'
import { CriteriaPage, criteriaSearch } from '@/features/criteria'
export const Route = createFileRoute('/_app/criteria')({
  validateSearch: criteriaSearch,
  component: CriteriaRoute,
})
function CriteriaRoute() {
  const search = Route.useSearch()
  const navigate = Route.useNavigate()
  return (
    <CriteriaPage
      key={search.goalId}
      search={search}
      change={(next) => void navigate({ search: next })}
    />
  )
}
