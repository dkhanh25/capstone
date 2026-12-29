import { useQuery } from '@tanstack/react-query'
import type { Goal } from '@/api/generated/uc01-goals'
import { getListPublishedCriteriaQueryKey } from '@/api/generated/uc07-catalog'
import { conditionsFor } from '@/features/mapping/scope'

/** "R3" alone means little, so add the condition's title when it can be read. */
export function useConditionNames(goal?: Goal) {
  const pins = goal?.criteria ?? []
  const query = useQuery({
    queryKey: [
      ...getListPublishedCriteriaQueryKey(),
      'conditions',
      pins.map((pin) => pin.criterionVersionId).sort(),
    ],
    enabled: pins.length > 0,
    queryFn: async () => {
      const found = await Promise.allSettled(pins.map(conditionsFor))
      return Object.fromEntries(
        found
          .flatMap((result) => (result.status === 'fulfilled' ? result.value : []))
          .map((c) => [`${c.criterionVersionId}:${c.conditionRef}`, c.title]),
      )
    },
  })
  return (versionId: string, ref: string) => {
    const title = query.data?.[`${versionId}:${ref}`]
    return title ? `${ref}. ${title}` : ref
  }
}
