import './today.css'
import { useQueryClient } from '@tanstack/react-query'
import { Link } from '@tanstack/react-router'
import { ArrowRight, Clock3, Play, Plus } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useGetGoal, useListGoals } from '@/api/generated/uc01-goals'
import { type Action, getListGoalActionsQueryKey } from '@/api/generated/uc05-actions'
import { env } from '@/app/config'
import { PageHeader } from '@/components/common'
import { Iteration } from '@/components/common/iteration'
import { ErrorState, LoadingState } from '@/components/feedback'
import {
  Button,
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from '@/components/ui'
import { ActionCard } from '@/features/actions'

import { Draft, usePlan } from '@/features/planning'
import { useWorkspace } from '@/stores'
import { RecentWork } from './recent-work'

export function nextAction<T extends Pick<Action, 'state' | 'position'>>(items: T[]) {
  for (const state of ['in_progress', 'planned', 'paused', 'blocked']) {
    const candidate = items
      .filter((item) => item.state === state)
      .sort((a, b) => a.position - b.position)[0]
    if (candidate) return candidate
  }
}

export function TodayPage({ goalId }: { goalId?: string }) {
  const active = useListGoals({ state: 'active', limit: 1 }, { query: { enabled: !goalId } })
  const id = goalId ?? active.data?.items[0]?.id
  return (
    <>
      <div className="today-heading">
        <PageHeader title="Hôm nay">
          <time className="today-date" suppressHydrationWarning>
            {new Date().toLocaleDateString('vi-VN', {
              weekday: 'long',
              day: 'numeric',
              month: 'long',
            })}
          </time>
          {id && (
            <Button variant="outline" asChild className="ml-auto max-md:text-xs">
              <Link to="/evidence" search={{ goalId: id }}>
                <Plus />
                Thêm minh chứng
              </Link>
            </Button>
          )}
        </PageHeader>
      </div>

      {!goalId && active.isError ? (
        <ErrorState retry={() => void active.refetch()} />
      ) : id ? (
        <Focus key={id} id={id} />
      ) : active.isPending ? (
        <LoadingState />
      ) : (
        <section className="iteration">
          <Iteration />
          <div className="iteration-copy">
            <h2>Chưa có mục tiêu đang thực hiện</h2>
            <p>Tạo mục tiêu mới hoặc tiếp tục một mục tiêu đã tạm dừng để bắt đầu buổi luyện.</p>
            <Button asChild>
              <Link to="/goals">Chọn hoặc tạo mục tiêu</Link>
            </Button>
          </div>
        </section>
      )}
    </>
  )
}

function Focus({ id }: { id: string }) {
  const goal = useGetGoal(id)
  const active = goal.isSuccess && goal.data.state === 'active'
  const plan = usePlan(id, active)
  const select = useWorkspace((s) => s.select)
  const readable = goal.isSuccess ? goal.data.id : undefined
  useEffect(() => {
    select(readable)
    return () => select()
  }, [select, readable])
  if (goal.isError)
    return (
      <div className="grid gap-4">
        <ErrorState
          retry={() => void goal.refetch()}
          expired={goal.error.response?.status === 401}
        />
        <Link className="underline" to="/goals">
          Chọn mục tiêu khác
        </Link>
      </div>
    )
  if (!goal.data) return <LoadingState />
  return (
    <div className="grid min-w-0 gap-5 [overflow-wrap:anywhere]">
      {!active ? (
        <section className="iteration">
          <Iteration />
          <div className="iteration-copy">
            <h2>{goal.data.state === 'paused' ? 'Mục tiêu đang tạm dừng' : 'Mục tiêu đã đóng'}</h2>
            <Button asChild>
              <Link to="/goals" search={{ goalId: id }}>
                Xem trạng thái mục tiêu
              </Link>
            </Button>
          </div>
        </section>
      ) : plan.isError ? (
        <ErrorState retry={() => void plan.refetch()} />
      ) : !plan.data ? (
        <LoadingState />
      ) : (
        <>
          <Session
            items={plan.data.items}
            id={id}
            revision={plan.data.planRevisionId}
            minutes={goal.data.minutesPerSession}
          />
          <RecentWork goal={goal.data} />
        </>
      )}
    </div>
  )
}

function Session({
  items,
  id,
  revision,
  minutes,
}: {
  items: Action[]
  id: string
  revision: string | null
  minutes: number | null
}) {
  const [base, setBase] = useState<string | null>()
  const empty = !items.length && env.VITE_ENABLE_ACTION_WRITES === 'true'
  const action = nextAction(items)
  const [openId, setOpenId] = useState<string>()
  const selected = items.find((item) => item.id === openId)
  const client = useQueryClient()
  const refresh = () => client.invalidateQueries({ queryKey: getListGoalActionsQueryKey(id) })
  const step = action?.step
  const ordered = [...items].sort((a, b) => a.position - b.position)
  const blocked = action?.state === 'blocked'
  return (
    <>
      <section className={empty ? 'iteration start-plan' : 'iteration'}>
        <Iteration />
        <div className="iteration-copy">
          {action && step ? (
            <>
              <div className="iteration-meta">
                <span aria-hidden className="step-marks">
                  {items.length <= 12 &&
                    ordered.map((item) => (
                      <i
                        key={item.id}
                        data-current={item.id === action.id}
                        data-done={item.state === 'completed'}
                      />
                    ))}
                </span>
                <span>
                  {blocked
                    ? 'Gỡ trở ngại'
                    : action.state === 'paused'
                      ? 'Bước đang tạm dừng'
                      : action.state === 'in_progress'
                        ? 'Tiếp tục bước đang làm'
                        : 'Bước tiếp theo'}{' '}
                  ({ordered.indexOf(action) + 1}/{items.length})
                </span>
              </div>
              <h2 className="text-balance">{step.task}</h2>
              {blocked && action.stateReason && <p>Trở ngại: {action.stateReason}</p>}
              <p>
                <span className="sr-only">Kết quả mong đợi: </span>
                {step.expectedOutput}
              </p>
            </>
          ) : (
            <>
              {empty && <span className="iteration-meta">Kế hoạch</span>}
              <h2>{items.length ? 'Không còn bước đang chờ' : 'Bạn muốn bắt đầu từ đâu?'}</h2>
              <p>Chọn một việc nhỏ vừa với thời gian bạn có.</p>
            </>
          )}
          <div className="iteration-actions">
            {empty ? (
              <>
                <Button onClick={() => setBase(revision)}>
                  <Plus />
                  Thêm bước
                </Button>
                {minutes && (
                  <span className="inline-flex items-center gap-2">
                    <Clock3 size={16} />
                    {minutes} phút
                  </span>
                )}
              </>
            ) : env.VITE_ENABLE_ACTION_WRITES === 'true' &&
              action?.state === 'in_progress' &&
              !selected ? (
              <Button asChild>
                <Link to="/plan" search={{ goalId: id, record: action.id }}>
                  <Play aria-hidden fill="currentColor" />
                  Ghi lại buổi luyện
                </Link>
              </Button>
            ) : env.VITE_ENABLE_ACTION_WRITES === 'true' && (action || selected) ? (
              <Sheet
                open={!!selected}
                onOpenChange={(next) => setOpenId(next ? action?.id : undefined)}
              >
                <SheetTrigger asChild>
                  <Button>
                    <Play aria-hidden fill="currentColor" />
                    {action?.state === 'in_progress'
                      ? 'Ghi lại buổi luyện'
                      : blocked
                        ? 'Xem trở ngại'
                        : action?.state === 'paused'
                          ? 'Tiếp tục luyện'
                          : 'Mở bước luyện'}
                  </Button>
                </SheetTrigger>
                {selected && (
                  <SheetContent className="w-full overflow-y-auto px-4 pb-6 [overflow-wrap:anywhere] sm:max-w-lg">
                    <SheetHeader className="px-0">
                      <SheetTitle>Buổi luyện hôm nay</SheetTitle>
                      <SheetDescription>
                        {selected.state === 'completed'
                          ? 'Bạn đã hoàn thành bước này. Kết quả được lưu trong kế hoạch.'
                          : 'Bạn có thể ghi lại điều đã thử và quay lại làm tiếp.'}
                      </SheetDescription>
                    </SheetHeader>
                    <ActionCard key={selected.id} action={selected} goalId={id} refresh={refresh} />
                    {action && selected.id !== action.id && (
                      <Button onClick={() => setOpenId(action.id)}>Mở bước tiếp theo</Button>
                    )}
                    <Button variant="outline" onClick={() => setOpenId(undefined)}>
                      Về Hôm nay
                    </Button>
                  </SheetContent>
                )}
              </Sheet>
            ) : (
              <Button asChild>
                <Link to="/plan" search={{ goalId: id }}>
                  <ArrowRight aria-hidden />
                  {action ? 'Mở kế hoạch' : 'Lên kế hoạch'}
                </Link>
              </Button>
            )}
            {action && env.VITE_ENABLE_ACTION_WRITES === 'true' && (
              <Link
                className="inline-flex min-h-11 items-center gap-2 underline underline-offset-4"
                to="/plan"
                search={{ goalId: id }}
              >
                Mở kế hoạch
              </Link>
            )}
            {step?.estimatedMinutes ? (
              <span className="inline-flex items-center gap-2">
                <Clock3 aria-hidden size={16} />
                {step.estimatedMinutes} phút
              </span>
            ) : null}
          </div>
        </div>
        {empty ? (
          <Link className="iteration-link" to="/plan" search={{ goalId: id }}>
            Lên kế hoạch <ArrowRight size={16} />
          </Link>
        ) : (
          <Link className="iteration-link" to="/evidence" search={{ goalId: id }}>
            Ghi minh chứng <ArrowRight aria-hidden size={16} />
          </Link>
        )}
      </section>
      {base !== undefined && (
        <Draft
          manualRoute
          goalId={id}
          initial={{ base }}
          latest={revision}
          refresh={refresh}
          close={(task) => {
            setBase(undefined)
            if (task) window.location.assign(`/plan?goalId=${encodeURIComponent(id)}`)
          }}
        />
      )}
      {step && (
        <dl className="completion">
          <dt>Điều kiện hoàn thành</dt>
          <dd>{step.completionCondition}</dd>
        </dl>
      )}
    </>
  )
}
