import { useQuery } from '@tanstack/react-query'
import {
  type Action,
  getListGoalActionsQueryKey,
  listGoalActions,
} from '@/api/generated/uc05-actions'
export function usePlan(goalId: string, enabled: boolean) {
  return useQuery({
    queryKey: [...getListGoalActionsQueryKey(goalId), 'all'],
    enabled,
    staleTime: 0,
    refetchOnWindowFocus: true,
    queryFn: async ({ signal }) => {
      const items: Action[] = []
      let cursor: string | undefined
      let planRevisionId: string | null | undefined
      const seen = new Set<string>()
      do {
        const page = await listGoalActions(goalId, { cursor, limit: 100 }, undefined, signal)
        if (
          page.goalId !== goalId ||
          (planRevisionId !== undefined && planRevisionId !== page.planRevisionId)
        )
          throw Error('Plan changed during pagination')
        planRevisionId = page.planRevisionId
        items.push(...page.items)
        cursor = page.nextCursor ?? undefined
        if (cursor && seen.has(cursor)) throw Error('Repeated cursor')
        if (cursor) seen.add(cursor)
      } while (cursor)
      return { items, planRevisionId }
    },
  })
}
