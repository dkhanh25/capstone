import { Link } from '@tanstack/react-router'
import { ArrowRight, Clock3, Play } from 'lucide-react'
import { useEffect } from 'react'
import { useGetGoal, useListGoals } from '@/api/generated/uc01-goals'
import type { Action } from '@/api/generated/uc05-actions'
import { env } from '@/app/config'
import { PageHeader } from '@/components/common'
import { Iteration } from '@/components/common/iteration'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { GoalSwitcher } from '@/features/goals'
import { usePlan } from '@/features/planning'
import { Checkpoints } from '@/features/schedule'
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
      <PageHeader title="Hôm nay">
        <time className="today-date" suppressHydrationWarning>
          {new Date().toLocaleDateString('vi-VN', {
            weekday: 'long',
            day: 'numeric',
            month: 'long',
          })}
        </time>
      </PageHeader>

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
      {env.VITE_ENABLE_REMINDERS === 'true' && (
        <div className="mt-6">
          <Checkpoints />
        </div>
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
      <div className="flex flex-wrap items-center justify-between gap-2">
        <Link to="/goals" search={{ goalId: id }} className="today-goal">
          {goal.data.title}
        </Link>
        <GoalSwitcher goalId={id} path="/today" />
      </div>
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
          <Session items={plan.data.items} id={id} />
          <RecentWork goal={goal.data} />
        </>
      )}
    </div>
  )
}

function Session({ items, id }: { items: Action[]; id: string }) {
  const action = nextAction(items)
  const step = action?.step
  const ordered = [...items].sort((a, b) => a.position - b.position)
  const blocked = action?.state === 'blocked'
  return (
    <>
      <section className="iteration">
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
                  · {ordered.indexOf(action) + 1}/{items.length}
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
              <h2>{items.length ? 'Không còn bước đang chờ' : 'Lên kế hoạch cho buổi đầu tiên'}</h2>
              <p>
                Trong Kế hoạch, chọn “Thêm bước thủ công” và ghi một việc bạn có thể làm trong buổi
                này.
              </p>
            </>
          )}
          <div className="iteration-actions">
            <Button asChild>
              <Link to="/plan" search={{ goalId: id }}>
                {action ? <Play aria-hidden fill="currentColor" /> : <ArrowRight aria-hidden />}
                {action ? 'Mở kế hoạch' : 'Lên kế hoạch'}
              </Link>
            </Button>
            {step?.estimatedMinutes ? (
              <span className="inline-flex items-center gap-2">
                <Clock3 aria-hidden size={16} />
                {step.estimatedMinutes} phút
              </span>
            ) : null}
          </div>
        </div>
        <Link className="iteration-link" to="/evidence" search={{ goalId: id }}>
          Ghi minh chứng <ArrowRight aria-hidden size={16} />
        </Link>
      </section>
      {step && (
        <dl className="completion">
          <dt>Điều kiện hoàn thành</dt>
          <dd>{step.completionCondition}</dd>
        </dl>
      )}
    </>
  )
}
