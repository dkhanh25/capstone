import { useQuery } from '@tanstack/react-query'
import {
  getListEvidenceQueryKey,
  listEvidence,
  listEvidenceRevisions,
} from '@/api/generated/uc02-evidence'

type Page = { nextCursor: string | null }
async function walk<T extends Page>(
  read: (cursor?: string) => Promise<T>,
  visit: (page: T) => boolean,
) {
  const seen = new Set<string>()
  let cursor: string | undefined
  do {
    const page = await read(cursor)
    if (visit(page)) return
    cursor = page.nextCursor ?? undefined
    if (cursor && seen.has(cursor)) return
    if (cursor) seen.add(cursor)
  } while (cursor)
}

/** Results store revision IDs. Learners recognise a title and a version number. */
export function useRevisionNames(goalId: string, ids: string[]) {
  const wanted = [...new Set(ids)].sort()
  const query = useQuery({
    queryKey: [...getListEvidenceQueryKey(goalId), 'names', wanted],
    enabled: wanted.length > 0,
    queryFn: async ({ signal }) => {
      const names: Record<string, string> = {}
      const missing = new Set(wanted)
      const evidence: string[] = []
      function name(id: string, title: string, revisionNo: number) {
        if (missing.delete(id)) names[id] = `${title}, bản ${revisionNo}`
      }
      await walk(
        (cursor) => listEvidence(goalId, { cursor, limit: 100 }, undefined, signal),
        (page) => {
          for (const item of page.items) {
            evidence.push(item.id)
            name(item.revisionId, item.title, item.revisionNo)
          }
          return false
        },
      )
      for (const id of evidence) {
        if (!missing.size) break
        await walk(
          (cursor) => listEvidenceRevisions(id, { cursor, limit: 100 }, undefined, signal),
          (page) => {
            for (const r of page.items) name(r.revisionId, r.title, r.revisionNo)
            return !missing.size
          },
        )
      }
      return names
    },
  })
  return (id: string) =>
    query.data?.[id] ?? (query.isPending ? 'Đang tải tên…' : 'Minh chứng không còn khả dụng')
}
