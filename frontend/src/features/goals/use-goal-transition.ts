import { useQueryClient } from '@tanstack/react-query'
import { responseHeaders } from '@/api'
import type { Goal } from '@/api/generated/uc01-goals'
import {
  type GoalTransitionEvent,
  getGetGoalQueryKey,
  getListGoalsQueryKey,
  useTransitionGoal,
} from '@/api/generated/uc01-goals'
export function useGoalTransition(id: string, goal: Goal | undefined, fetching: boolean) {
  const client = useQueryClient()
  const tag = goal && responseHeaders(goal)?.etag
  const transition = useTransitionGoal({
    mutation: {
      onSettled: async (_, error) => {
        if (error?.response?.status === 401) return
        // A lost response can still mean the transition was committed.
        await Promise.all([
          client.invalidateQueries({ queryKey: getGetGoalQueryKey(id) }),
          client.invalidateQueries({ queryKey: getListGoalsQueryKey() }),
        ])
      },
    },
  })

  const busy = transition.isPending || fetching
  function submit(event: GoalTransitionEvent) {
    if (busy || typeof tag !== 'string') return
    transition.mutate({ id, data: { event }, headers: { 'If-Match': tag } })
  }

  return { transition, busy, tag, submit }
}
