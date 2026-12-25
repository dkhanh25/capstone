import { createFileRoute } from '@tanstack/react-router'
import { getGetCurrentSessionQueryOptions } from '@/api/generated/uc00-accounts'
import { getListGoalsQueryOptions } from '@/api/generated/uc01-goals'
import { GoalsPage, goalParams, goalSearch } from '@/features/goals'
export const Route = createFileRoute('/_app/goals/')({
  validateSearch: goalSearch,
  loaderDeps: ({ search }) => search,
  loader: async ({ context: { queryClient }, deps }) => {
    await queryClient.prefetchQuery(getGetCurrentSessionQueryOptions())
    if (queryClient.getQueryData(getGetCurrentSessionQueryOptions().queryKey))
      void queryClient.prefetchQuery(getListGoalsQueryOptions(goalParams(deps)))
  },
  component: GoalsRoute,
})
function GoalsRoute() {
  const navigate = Route.useNavigate()
  return <GoalsPage search={Route.useSearch()} change={(search) => void navigate({ search })} />
}
