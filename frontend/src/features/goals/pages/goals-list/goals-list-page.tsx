import { useListGoals } from '@/api/generated/uc01-goals'
import { EmptyState, PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { useWorkspace } from '@/stores'
import { goalParams, type Search } from '../../schemas'
import { CreateGoalSheet, GoalList } from './components'
export function GoalsPage({ search, change }: { search: Search; change: (value: Search) => void }) {
  const query = useListGoals(goalParams(search))
  const goalId = useWorkspace((state) => state.goalId)
  const select = useWorkspace((state) => state.select)
  const items = query.data?.items ?? []
  const selected = items.find((item) => item.id === goalId) ?? items[0]
  const next = query.data?.nextCursor
  return (
    <>
      <PageHeader title="Mục tiêu">
        <div className="flex flex-wrap items-center gap-3">
          {query.data &&
            query.error?.response?.status !== 401 &&
            query.error?.response?.status !== 403 && (
              <CreateGoalSheet
                onCreated={(id) => {
                  select(id)
                  if (search.cursor || search.state) change({})
                }}
              />
            )}
          <select
            className="filter"
            aria-label="Trạng thái mục tiêu"
            value={search.state ?? ''}
            onChange={(e) => change({ state: (e.target.value || undefined) as Search['state'] })}
          >
            <option value="">Tất cả trạng thái</option>
            <option value="active">Đang thực hiện</option>
            <option value="paused">Tạm dừng</option>
            <option value="closed">Đã đóng</option>
          </select>
        </div>
      </PageHeader>
      {query.isPending ? (
        <LoadingState />
      ) : query.isError ? (
        <ErrorState
          retry={() => void query.refetch()}
          expired={query.error.response?.status === 401}
        />
      ) : selected ? (
        <GoalList items={items} selected={selected} select={select} />
      ) : (
        <EmptyState>Chưa có mục tiêu phù hợp.</EmptyState>
      )}
      <div className="mt-4 flex justify-end gap-3">
        {search.cursor && (
          <Button variant="outline" onClick={() => change({ state: search.state })}>
            Trang đầu
          </Button>
        )}
        {next && <Button onClick={() => change({ ...search, cursor: next })}>Tiếp theo</Button>}
      </div>
    </>
  )
}
