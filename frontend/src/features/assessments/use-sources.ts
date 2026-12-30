import { useQuery } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import {
  type EvidenceRevision,
  getListEvidenceQueryKey,
  listEvidence,
  listEvidenceRevisions,
  type SourceKind,
} from '@/api/generated/uc02-evidence'

export type Source = EvidenceRevision & { kind: SourceKind; evidenceId?: string }
type Page<T> = { items: T[]; nextCursor: string | null }
async function* pages<T>(load: (cursor?: string) => Promise<Page<T>>) {
  const seen = new Set<string>()
  let cursor: string | undefined
  do {
    const page = await load(cursor)
    yield* page.items
    cursor = page.nextCursor ?? undefined
    if (cursor && seen.has(cursor)) throw Error('Repeated cursor')
    if (cursor) seen.add(cursor)
  } while (cursor)
}

// Assessments pin revisions, not evidence IDs. Prefer current matches and
// only walk older histories when the requested revisions are still missing.
export function useSources(goalId: string, ids: string[]) {
  return useQuery({
    queryKey: [...getListEvidenceQueryKey(goalId), 'assessment-sources', ids],
    staleTime: 0,
    retry: (count, error) =>
      count < 1 && isAxiosError(error) && (!error.response || error.response.status >= 500),
    retryDelay: 500,
    queryFn: async ({ signal }) => {
      if (!ids.length) return {} as Record<string, Source>
      const found = new Map<string, Source>()
      const older = []
      for await (const row of pages((cursor) =>
        listEvidence(goalId, { cursor, limit: 100 }, undefined, signal),
      )) {
        if (row.revisionNo > 1) older.push(row)
        if (!ids.includes(row.revisionId)) continue
        const page = await listEvidenceRevisions(row.id, { limit: 100 }, undefined, signal)
        for (const r of page.items)
          if (ids.includes(r.revisionId))
            found.set(r.revisionId, { ...r, kind: row.sourceKind, evidenceId: row.id })
        if (found.size === ids.length) break
      }
      for (const row of older) {
        if (found.size === ids.length) break
        for await (const r of pages((cursor) =>
          listEvidenceRevisions(row.id, { cursor, limit: 100 }, undefined, signal),
        )) {
          if (ids.includes(r.revisionId))
            found.set(r.revisionId, { ...r, kind: row.sourceKind, evidenceId: row.id })
          if (found.size === ids.length) break
        }
      }
      return Object.fromEntries(found)
    },
  })
}
