import { createFileRoute } from '@tanstack/react-router'
import { getGetCurrentSessionQueryOptions } from '@/api/generated/uc00-accounts'
import { getListEvidenceQueryOptions } from '@/api/generated/uc02-evidence'
import { EvidencePage, evidenceSearch, params } from '@/features/evidence'
export const Route = createFileRoute('/_app/evidence')({
  validateSearch: evidenceSearch,
  loaderDeps: ({ search }) => search,
  loader: async ({ deps, context: { queryClient } }) => {
    if (!deps.goalId) return
    const session = getGetCurrentSessionQueryOptions()
    await queryClient.prefetchQuery(session)
    if (queryClient.getQueryData(session.queryKey))
      void queryClient.prefetchQuery(getListEvidenceQueryOptions(deps.goalId, params(deps)))
  },
  component: EvidenceRoute,
})
function EvidenceRoute() {
  const search = Route.useSearch()
  const navigate = Route.useNavigate()
  return (
    <EvidencePage
      key={search.goalId}
      search={search}
      change={(value) => void navigate({ search: value })}
    />
  )
}
