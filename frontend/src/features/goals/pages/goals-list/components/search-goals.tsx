import { useQuery } from '@tanstack/react-query'
import { Search as SearchIcon } from 'lucide-react'
import { useState } from 'react'
import { type GoalSummary, getListGoalsQueryKey, listGoals } from '@/api/generated/uc01-goals'
import { ErrorState } from '@/components/feedback'
import { Input } from '@/components/ui'
import type { Search } from '../../../schemas'

function normalize(s: string) {
  return s
    .toLocaleLowerCase('vi')
    .normalize('NFD')
    .replace(/\p{M}/gu, '')
    .replaceAll('đ', 'd')
    .trim()
}
export function SearchGoals({
  state,
  choose,
  inline = false,
}: {
  state: Search['state']
  choose: (id: string) => void
  inline?: boolean
}) {
  const [value, update] = useState('')
  const needle = normalize(value)
  const all = useQuery({
    queryKey: [...getListGoalsQueryKey(), 'search', state],
    enabled: !!needle,
    queryFn: async ({ signal }) => {
      const items: GoalSummary[] = []
      const visited = new Set<string>()
      let cursor: string | undefined
      do {
        const page = await listGoals({ state, cursor, limit: 100 }, undefined, signal)
        items.push(...page.items)
        cursor = page.nextCursor ?? undefined
        if (cursor && visited.has(cursor)) throw Error('Repeated cursor')
        if (cursor) visited.add(cursor)
      } while (cursor)
      return items
    },
  })
  const hits = all.data?.filter((g) => normalize(g.title).includes(needle)) ?? []
  return (
    <search
      className={inline ? 'grid gap-2' : 'goal-search'}
      onKeyDown={(e) => {
        if (e.key === 'Escape') update('')
      }}
    >
      <div className="relative">
        <SearchIcon
          aria-hidden
          size={17}
          className="pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 text-muted-foreground"
        />
        <Input
          type="search"
          className="pl-9"
          aria-label="Tìm mục tiêu"
          placeholder="Tìm mục tiêu"
          autoComplete="off"
          onKeyDown={(event) => {
            if (event.key !== 'Enter' || event.nativeEvent.isComposing) return
            if (!needle || !all.isSuccess || !hits[0]) return
            event.preventDefault()
            choose(hits[0].id)
            update('')
          }}
          value={value}
          onChange={(e) => update(e.target.value)}
        />
      </div>
      {needle && (
        <div className={inline ? 'max-h-[50dvh] overflow-y-auto' : 'search-results'}>
          {all.isError ? (
            <ErrorState retry={() => void all.refetch()} />
          ) : all.isPending ? (
            <p role="status" className="p-2 text-muted-foreground">
              Đang tìm…
            </p>
          ) : !hits.length ? (
            <p role="status" className="p-2">
              Không có mục tiêu nào tên “{value.trim()}”.
            </p>
          ) : (
            hits.map((g) => (
              <button
                type="button"
                className="block min-h-11 w-full rounded-lg px-3 py-2 text-left [overflow-wrap:anywhere] hover:bg-muted"
                key={g.id}
                onClick={() => {
                  choose(g.id)
                  update('')
                }}
              >
                {g.title}
              </button>
            ))
          )}
        </div>
      )}
    </search>
  )
}
