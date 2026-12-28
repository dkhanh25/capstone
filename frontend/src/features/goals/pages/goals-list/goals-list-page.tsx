import { useState } from 'react'
import { type Goal, useListGoals } from '@/api/generated/uc01-goals'
import { EmptyState, PageHeader } from '@/components/common'
import { Iteration } from '@/components/common/iteration'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { goalParams, type Search } from '../../schemas'
import { CreateGoalSheet, EditGoalSheet, GoalList, SearchGoals } from './components'
export function GoalsPage({ search, change }: { search: Search; change: (value: Search) => void }) {
  const [editing, setEditing] = useState<Goal>()
  const query = useListGoals(goalParams(search))
  const items = query.data?.items ?? []
  const selected = search.goalId ?? items[0]?.id
  const next = query.data?.nextCursor
  return (
    <>
      <div className="goal-heading">
        <PageHeader title="Mục tiêu">
          <div className="goal-tools">
            <SearchGoals
              state={search.state}
              choose={(goalId) => change({ goalId, state: search.state })}
            />
            {query.data &&
              query.error?.response?.status !== 401 &&
              query.error?.response?.status !== 403 && (
                <CreateGoalSheet items={items} onCreated={(goalId) => change({ goalId })} />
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
      </div>
      {query.isPending ? (
        <LoadingState />
      ) : query.isError ? (
        <ErrorState
          retry={() => void query.refetch()}
          expired={query.error.response?.status === 401}
        />
      ) : selected ? (
        <GoalList
          items={items}
          selected={selected}
          select={(goalId) => change({ ...search, goalId })}
          edit={setEditing}
        />
      ) : (
        <div className={!search.state && !search.cursor ? 'iteration goal-empty' : undefined}>
          {!search.state && !search.cursor && <Iteration />}
          <EmptyState>
            {search.state || search.cursor ? (
              'Chưa có mục tiêu phù hợp.'
            ) : (
              <div className="iteration-copy">
                <h2>Chưa có mục tiêu nào.</h2>
                <p>
                  Chọn “Tạo mục tiêu” ở trên và ghi kỹ năng bạn muốn luyện, ví dụ “Viết ca kiểm thử
                  cho giá trị biên”.
                </p>
                <a className="w-fit underline underline-offset-4" href="/guide">
                  Xem ví dụ từng bước
                </a>
              </div>
            )}
          </EmptyState>
        </div>
      )}
      {editing && (
        <EditGoalSheet
          initial={editing}
          close={(saved) => {
            setEditing(undefined)
            if (saved && search.cursor) change({ state: search.state, goalId: saved.id })
          }}
        />
      )}
      <div className="mt-4 flex justify-end gap-3">
        {search.cursor && (
          <Button variant="outline" onClick={() => change({ state: search.state })}>
            Trang đầu
          </Button>
        )}
        {next && (
          <Button onClick={() => change({ state: search.state, cursor: next })}>Tiếp theo</Button>
        )}
      </div>
    </>
  )
}
