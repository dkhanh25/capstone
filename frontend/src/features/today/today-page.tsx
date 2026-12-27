import { ArrowRight, Clock3 } from 'lucide-react'
import { useEffect } from 'react'
import { useGetGoal, useListGoals } from '@/api/generated/uc01-goals'
import type { Action } from '@/api/generated/uc05-actions'
import { env } from '@/app/config'
import { PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { GoalSwitcher } from '@/features/goals'
import { usePlan } from '@/features/planning'
import { Checkpoints } from '@/features/schedule'
import { useWorkspace } from '@/stores'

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
      <PageHeader title="Hôm nay" />
      {env.VITE_ENABLE_REMINDERS === 'true' && (
        <div className="mb-4 max-w-3xl">
          <Checkpoints />
        </div>
      )}
      {!goalId && active.isError ? (
        <ErrorState retry={() => void active.refetch()} />
      ) : id ? (
        <Focus key={id} id={id} />
      ) : active.isPending ? (
        <LoadingState />
      ) : (
        <section className="panel grid justify-items-start gap-4">
          <h2>Chưa có mục tiêu đang thực hiện</h2>
          <p>Tạo mục tiêu mới hoặc tiếp tục một mục tiêu đã tạm dừng để bắt đầu buổi luyện.</p>
          <Button asChild>
            <a href="/goals">Chọn hoặc tạo mục tiêu</a>
          </Button>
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
  const target = `?goalId=${encodeURIComponent(id)}`
  if (goal.isError)
    return (
      <div className="grid gap-4">
        <ErrorState
          retry={() => void goal.refetch()}
          expired={goal.error.response?.status === 401}
        />
        <a className="underline" href="/goals">
          Chọn mục tiêu khác
        </a>
      </div>
    )
  if (!goal.data) return <LoadingState />
  return (
    <div className="grid max-w-3xl gap-5 [overflow-wrap:anywhere]">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <a href={`/goals${target}`} className="text-lg font-semibold hover:underline">
          {goal.data.title}
        </a>
        <GoalSwitcher goalId={id} path="/today" />
      </div>
      {!active ? (
        <section className="panel grid justify-items-start gap-4">
          <h2>{goal.data.state === 'paused' ? 'Mục tiêu đang tạm dừng' : 'Mục tiêu đã đóng'}</h2>
          <Button asChild>
            <a href={`/goals${target}`}>Xem trạng thái mục tiêu</a>
          </Button>
        </section>
      ) : plan.isError ? (
        <ErrorState retry={() => void plan.refetch()} />
      ) : !plan.data ? (
        <LoadingState />
      ) : (
        <Session items={plan.data.items} target={target} />
      )}
    </div>
  )
}

function Session({ items, target }: { items: Action[]; target: string }) {
  const action = nextAction(items)
  const step = action?.step
  const blocked = action?.state === 'blocked'
  return (
    <section className="panel grid gap-6 sm:p-9">
      {action && step ? (
        <>
          <div className="flex flex-wrap items-center justify-between gap-2 font-semibold">
            <span className="text-ring">
              {blocked
                ? 'Gỡ trở ngại'
                : action.state === 'paused'
                  ? 'Bước đang tạm dừng'
                  : action.state === 'in_progress'
                    ? 'Tiếp tục bước đang làm'
                    : 'Bước tiếp theo'}{' '}
              · {action.position}/{items.length}
            </span>
            {step.estimatedMinutes && (
              <span className="inline-flex items-center gap-2">
                <Clock3 aria-hidden size={16} />
                {step.estimatedMinutes} phút
              </span>
            )}
          </div>
          <h2 className="text-balance text-2xl sm:text-3xl">{step.task}</h2>
          {blocked && action.stateReason && <p>Trở ngại: {action.stateReason}</p>}
          <dl className="grid gap-5 border-y py-6 sm:grid-cols-2">
            <div>
              <dt className="mb-1 text-muted-foreground">Kết quả mong đợi</dt>
              <dd className="text-base">{step.expectedOutput}</dd>
            </div>
            <div>
              <dt className="mb-1 text-muted-foreground">Điều kiện hoàn thành</dt>
              <dd className="text-base">{step.completionCondition}</dd>
            </div>
          </dl>
        </>
      ) : (
        <>
          <h2>{items.length ? 'Không còn bước đang chờ' : 'Lên kế hoạch cho buổi đầu tiên'}</h2>
          <p>
            Trong Kế hoạch, chọn “Thêm bước thủ công” và ghi một việc bạn có thể làm trong buổi này.
          </p>
        </>
      )}
      <div className="flex flex-wrap gap-3">
        <Button asChild className="min-h-11">
          <a href={`/plan${target}`}>
            {action ? 'Mở kế hoạch' : 'Lên kế hoạch'}
            <ArrowRight aria-hidden />
          </a>
        </Button>
        <Button asChild variant="outline" className="min-h-11">
          <a href={`/evidence${target}`}>Ghi minh chứng</a>
        </Button>
      </div>
    </section>
  )
}
