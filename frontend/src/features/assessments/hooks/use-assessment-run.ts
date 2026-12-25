import { type RunStatus, useGetAssessmentRun } from '@/api/generated/assessment'
export function pollInterval(run?: RunStatus, now = Date.now()) {
  if (run?.state !== 'pending') return false
  const remaining = Date.parse(run.deadlineAt) - now
  return remaining > 0 ? Math.min(2000, remaining) : false
}
export function useAssessmentRun(id: string) {
  return useGetAssessmentRun(id, {
    query: {
      enabled: Boolean(id),
      staleTime: 0,
      refetchOnWindowFocus: true,
      refetchInterval: (query) => pollInterval(query.state.data),
    },
  })
}
