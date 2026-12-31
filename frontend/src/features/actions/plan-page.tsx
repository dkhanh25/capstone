import { useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { CalendarDays, Check, ChevronRight, Plus } from 'lucide-react'
import { useEffect, useState } from 'react'
import { z } from 'zod'
import { useGetGoal } from '@/api/generated/uc01-goals'
import { getListGoalActionsQueryKey } from '@/api/generated/uc05-actions'
import { env } from '@/app/config'
import { PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { useGoalTransition } from '@/features/goals'
import { Draft, usePlan } from '@/features/planning'
import { useWorkspace } from '@/stores'
import { ActionCard, states } from './action-card'
import { PracticePage } from './practice-page'
import { SuggestionFeedback } from './suggestion-feedback'

const stepIdSchema = z.string().min(1).optional().catch(undefined)
export const planSearch = z.object({
  record: stepIdSchema,
  stepId: stepIdSchema,
  intent: z.enum(['result', 'complete']).optional().catch(undefined),
  goalId: z
    .string()
    .regex(/^[a-zA-Z0-9_-]+$/)
    .optional()
    .catch(undefined),
})
type PlanProps = z.infer<typeof planSearch>
export function PlanPage({ goalId, ...search }: PlanProps) {
  return (
    <>
      {!goalId && <PageHeader title="Kế hoạch" />}
      {goalId ? (
        <Plan
          key={search.record ? `practice:${search.record}` : `plan:${search.stepId ?? goalId}`}
          goalId={goalId}
          {...search}
        />
      ) : (
        <div className="panel">
          <a className="underline" href="/goals">
            Chọn mục tiêu để xem kế hoạch
          </a>
        </div>
      )}
    </>
  )
}

function Plan({ goalId, record, intent, stepId }: PlanProps & { goalId: string }) {
  const client = useQueryClient()
  const goal = useGetGoal(goalId, { query: { structuralSharing: false } })
  const { transition, busy, tag, submit } = useGoalTransition(goalId, goal.data, goal.isFetching)
  const [selected, select] = useState<string | undefined>(stepId)
  const plan = usePlan(goalId, goal.isSuccess)
  const [base, setBase] = useState<string | null>()
  const [filter, setFilter] = useState('')
  const [message, setMessage] = useState('')
  const choose = useWorkspace((s) => s.select)
  useEffect(() => {
    if (goal.data) choose(goalId)
  }, [goalId, goal.data, choose])
  if (
    goal.isError ||
    (plan.isError && !plan.data) ||
    (isAxiosError(plan.error) && [401, 403, 404].includes(plan.error.response?.status ?? 0))
  )
    return <ErrorState retry={() => void (goal.isError ? goal : plan).refetch()} />
  if (!goal.data || !plan.data) return <LoadingState />
  const items = plan.data.items
  const rows = items.filter((a) => !filter || a.state === filter)
  async function refresh() {
    await client.invalidateQueries({ queryKey: getListGoalActionsQueryKey(goalId) })
  }

  const active =
    rows.find((a) => a.id === selected) ??
    rows.find((a) => a.state === 'in_progress') ??
    rows.find((a) => a.state === 'planned' || a.state === 'paused') ??
    rows[0]
  if (record) {
    const index = items.findIndex((a) => a.id === record)
    return (
      <PracticePage
        key={record}
        action={items[index]}
        goalId={goalId}
        count={items.length}
        number={index + 1}
        goalState={goal.data.state}
        refresh={refresh}
        intent={intent}
      />
    )
  }
  const paused = goal.data.state === 'paused'
  return (
    <>
      <PageHeader title="Kế hoạch">
        <Button
          variant="outline"
          disabled={base !== undefined}
          onClick={() => {
            setBase(plan.data.planRevisionId)
            setMessage('')
          }}
        >
          <Plus />
          Thêm bước
        </Button>
      </PageHeader>
      <div className="grid min-w-0 gap-5 [overflow-wrap:anywhere]">
        {message && <p role="status">{message}</p>}
        {base !== undefined && (
          <Draft
            manualRoute
            initial={{ base }}
            latest={plan.data.planRevisionId}
            refresh={refresh}
            goalId={goalId}
            close={(task) => {
              setBase(undefined)
              if (task) {
                setFilter('')
                select(undefined)
                setMessage(`Đã thêm bước · ${task}`)
              }
            }}
          />
        )}

        <div className="goals min-[962px]:grid-cols-[1.12fr_1fr]">
          <div className="grid min-w-0 gap-5 max-[961px]:contents">
            <section className="panel grid gap-5 md:p-7">
              <div className="flex items-center justify-between gap-3">
                <h2 className="text-[19px]">{goal.data.title}</h2>
                <span className="shrink-0 rounded border bg-muted px-2 py-1 font-mono text-xs">
                  {plan.data.items.filter((a) => a.state === 'completed').length}/
                  {plan.data.items.length} bước
                </span>
              </div>
              <div className="divide-y">
                {rows.map((a) => (
                  <button
                    type="button"
                    key={a.id}
                    className="flex min-h-[70px] w-full items-center gap-3 py-3 text-left hover:bg-muted aria-pressed:text-ring"
                    aria-pressed={active === a}
                    onClick={() => select(a.id)}
                  >
                    <span
                      className={
                        a.state === 'completed'
                          ? 'grid size-7 shrink-0 place-items-center rounded-full bg-primary text-white'
                          : a === active
                            ? 'grid size-7 shrink-0 place-items-center rounded-full bg-[#ff6937] text-xs text-primary'
                            : 'grid size-7 shrink-0 place-items-center rounded-full border bg-muted text-xs'
                      }
                    >
                      {a.state === 'completed' ? <Check size={16} /> : items.indexOf(a) + 1}
                    </span>
                    <span className="min-w-0">
                      <strong
                        className="line-clamp-2 font-semibold [overflow-wrap:anywhere]"
                        title={a.step.task}
                      >
                        {a.step.task}
                      </strong>
                      <span className="description">
                        {paused && a.state !== 'completed'
                          ? 'Mục tiêu tạm dừng'
                          : a.latestResult?.actionRevisionId === a.revisionId
                            ? 'Đã ghi kết quả'
                            : states[a.state]}
                      </span>
                    </span>
                    <ChevronRight className="ml-auto shrink-0" size={16} />
                  </button>
                ))}
              </div>
              {!rows.length && (
                <p>
                  {filter
                    ? 'Không có bước phù hợp.'
                    : 'Kế hoạch chưa có bước nào. Chọn “Thêm bước” để bắt đầu.'}
                </p>
              )}
              <div className="flex flex-wrap items-center justify-between gap-2 border-t pt-3 text-[13px] font-medium text-muted-foreground">
                {goal.data.state !== 'closed' && (
                  <button
                    type="button"
                    className="min-h-10"
                    disabled={!tag || busy}
                    onClick={() => submit(paused ? 'resume' : 'pause')}
                  >
                    {paused ? 'Tiếp tục mục tiêu' : 'Tạm dừng mục tiêu'}
                  </button>
                )}
                {env.VITE_ENABLE_REMINDERS === 'true' && (
                  <a className="inline-flex items-center gap-1" href={`/schedule?goalId=${goalId}`}>
                    Lịch rà soát <CalendarDays size={15} />
                  </a>
                )}
              </div>
              {transition.isError && (
                <p role="alert">Chưa xác nhận được thay đổi. Kiểm tra lại trạng thái mục tiêu.</p>
              )}
            </section>
            {goal.data.state !== 'closed' && (
              <Button
                variant="outline"
                className="w-full max-w-[370px] max-[961px]:order-last"
                disabled={!tag || busy}
                onClick={() => submit('close')}
              >
                Đóng mục tiêu
              </Button>
            )}
          </div>
          <div className="min-w-0">
            {items.map((action, index) => (
              <div key={action.id} hidden={action !== active}>
                <ActionCard
                  number={index + 1}
                  action={action}
                  goalId={goalId}
                  refresh={refresh}
                  goalPaused={paused}
                  readOnly={goal.data.state === 'closed'}
                />
              </div>
            ))}
          </div>
        </div>
        <div className="flex flex-wrap items-center gap-4 text-[13px] text-muted-foreground">
          <select
            aria-label="Lọc trạng thái bước"
            className="filter"
            value={filter}
            onChange={(e) => setFilter(e.target.value)}
          >
            <option value="">Tất cả bước ({plan.data.items.length})</option>
            {Object.entries(states).map(([k, v]) => (
              <option key={k} value={k}>
                {v}
              </option>
            ))}
          </select>

          {env.VITE_ENABLE_REVIEWS === 'true' && (
            <a href={`/history?goalId=${goalId}`}>Tổng kết và lịch sử</a>
          )}
          <a className="hidden md:inline" href={`/goals?goalId=${goalId}`}>
            Mục tiêu
          </a>
          <a className="hidden md:inline" href={`/evidence?goalId=${goalId}`}>
            Minh chứng
          </a>
        </div>
        {['mock', 'mapping-test'].includes(import.meta.env.MODE) && goalId === 'g1' && (
          <details className="panel">
            <summary className="cursor-pointer font-semibold">
              Gợi ý mẫu · Kiểm tra giá trị ngay ngoài biên
            </summary>
            <p className="my-3">
              Thử thêm đầu vào 6 khi hàm chỉ nhận số từ 1 đến 5. Đây là ví dụ để thử phản hồi, không
              làm thay đổi kế hoạch.
            </p>
            <SuggestionFeedback id="s1" version="sv1" />
          </details>
        )}
      </div>
    </>
  )
}
