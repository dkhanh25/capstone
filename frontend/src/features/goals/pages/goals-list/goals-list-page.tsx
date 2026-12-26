import { useEffect, useState } from 'react'
import { type Goal, useListGoals } from '@/api/generated/uc01-goals'
import { EmptyState, PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { useWorkspace } from '@/stores'
import { goalParams, type Search } from '../../schemas'
import { CreateGoalSheet, EditGoalSheet, GoalList } from './components'
export function GoalsPage({ search, change }: { search: Search; change: (value: Search) => void }) {
  const [editing, setEditing] = useState<Goal>()
  const query = useListGoals(goalParams(search))
  // A newly created goal may be outside the old filter until the next list loads.
  const [goalId, select] = useState(() => search.goalId ?? useWorkspace.getState().goalId)
  const showInNavigation = useWorkspace((state) => state.select)
  const items = query.data?.items ?? []
  const selected = items.find((item) => item.id === goalId) ?? items[0]
  useEffect(() => {
    showInNavigation(selected?.id)
  }, [selected?.id, showInNavigation])
  const next = query.data?.nextCursor
  return (
    <>
      <PageHeader title="Mục tiêu">
        <div className="flex flex-wrap items-center gap-3">
          {query.data &&
            query.error?.response?.status !== 401 &&
            query.error?.response?.status !== 403 && (
              <CreateGoalSheet
                items={items}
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
        <GoalList items={items} selected={selected} select={select} edit={setEditing} />
      ) : (
        <EmptyState>
          {search.state || search.cursor ? (
            'Chưa có mục tiêu phù hợp.'
          ) : (
            <div className="grid gap-2">
              <strong>Chưa có mục tiêu nào.</strong>
              <p>
                Chọn “Tạo mục tiêu” ở trên và ghi kỹ năng bạn muốn luyện, ví dụ “Viết ca kiểm thử
                cho giá trị biên”.
              </p>
              <a className="text-ring underline" href="/guide">
                Xem ví dụ từng bước
              </a>
            </div>
          )}
        </EmptyState>
      )}
      {editing && (
        <EditGoalSheet
          initial={editing}
          close={(saved) => {
            setEditing(undefined)
            if (saved) {
              select(saved.id)
              if (search.cursor) change({ state: search.state })
            }
          }}
        />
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
