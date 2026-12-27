import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import { type GoalSummary, getListGoalsQueryKey, listGoals } from '@/api/generated/uc01-goals'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button, Input } from '@/components/ui'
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
}: {
  state: Search['state']
  choose: (id: string) => void
}) {
  const [open, toggle] = useState(false)
  const [value, update] = useState('')
  const needle = normalize(value)
  const all = useQuery({
    queryKey: [...getListGoalsQueryKey(), 'search', state],
    enabled: open && !!needle,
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
    <div className="grid w-full gap-2">
      <Button
        type="button"
        variant="outline"
        className="justify-self-start"
        aria-expanded={open}
        onClick={() => toggle(!open)}
      >
        {open ? 'Đóng tìm kiếm' : 'Tìm mục tiêu'}
      </Button>
      {open && (
        <div className="grid min-w-0 gap-2">
          <Input
            type="search"
            aria-label="Tên mục tiêu cần tìm"
            placeholder="Tìm theo tên trong tất cả các trang"
            value={value}
            onChange={(e) => update(e.target.value)}
          />
          {needle &&
            (all.isError ? (
              <ErrorState retry={() => void all.refetch()} />
            ) : all.isPending ? (
              <LoadingState />
            ) : (
              <div className="grid max-h-64 gap-1 overflow-auto">
                {!hits.length && <p role="status">Không tìm thấy mục tiêu phù hợp.</p>}
                {hits.map((g) => (
                  <button
                    type="button"
                    className="min-h-11 rounded-lg p-2 text-left [overflow-wrap:anywhere] hover:bg-muted"
                    key={g.id}
                    onClick={() => {
                      choose(g.id)
                      toggle(false)
                      update('')
                    }}
                  >
                    {g.title}
                  </button>
                ))}
              </div>
            ))}
        </div>
      )}
    </div>
  )
}
