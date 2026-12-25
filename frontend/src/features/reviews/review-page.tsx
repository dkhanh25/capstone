import { useQueryClient } from '@tanstack/react-query'
import { useEffect, useState } from 'react'
import { useGetGoal } from '@/api/generated/uc01-goals'
import {
  getListGoalHistoryQueryKey,
  type HistoryEvent,
  useGetGoalResume,
  useListGoalHistory,
} from '@/api/generated/uc06-reviews'
import { PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { usePlan } from '@/features/planning'
import { formatDate } from '@/lib/date'
import { useWorkspace } from '@/stores'
import { choices, observations, ReviewForm } from './review-form'

const kinds = {
  action_result: 'Kết quả bước',
  action_transition: 'Trạng thái bước',
  evidence: 'Minh chứng',
  feedback: 'Phản hồi',
  review: 'Tổng kết',
  plan_revision: 'Kế hoạch',
  assessment: 'Đánh giá',
  goal_change: 'Mục tiêu',
  dispute: 'Ý kiến về đánh giá',
}
const comparisons = {
  not_applicable: '',
  comparable: 'Cùng phạm vi và phương pháp.',
  criterion_changed: 'Tiêu chí đã đổi. Không so sánh trực tiếp.',
  method_changed: 'Phương pháp đã đổi. Đây là cách diễn giải khác.',
  scope_changed: 'Phạm vi đã đổi. Không so sánh trực tiếp.',
}

export function ReviewPage({ goalId }: { goalId?: string }) {
  return (
    <>
      <PageHeader title="Tổng kết và lịch sử" />
      {goalId ? (
        <Workspace goalId={goalId} />
      ) : (
        <a className="underline" href="/goals">
          Chọn mục tiêu để xem lịch sử
        </a>
      )}
    </>
  )
}
function Workspace({ goalId }: { goalId: string }) {
  const goal = useGetGoal(goalId)
  const client = useQueryClient()
  const select = useWorkspace((s) => s.select)
  const [cursor, setCursor] = useState<string>()
  const [editing, edit] = useState(false)
  const [message, notify] = useState('')
  const options = {
    query: { enabled: goal.isSuccess, staleTime: 0, gcTime: 0, refetchOnWindowFocus: true },
  }
  const resume = useGetGoalResume(goalId, options)
  const history = useListGoalHistory(goalId, { cursor, limit: 10 }, options)
  const plan = usePlan(goalId, goal.isSuccess)
  useEffect(() => {
    if (goal.data) select(goalId)
  }, [goal.data, goalId, select])
  async function refresh() {
    setCursor(undefined)
    await Promise.all([
      resume.refetch(),
      plan.refetch(),
      client.invalidateQueries({ queryKey: getListGoalHistoryQueryKey(goalId) }),
    ])
  }
  if (
    goal.isError ||
    (resume.isError && !resume.data) ||
    (resume.error && [401, 404].includes(resume.error.response?.status ?? 0))
  )
    return <ErrorState retry={() => void (goal.isError ? goal : resume).refetch()} />
  if (!goal.data || !resume.data) return <LoadingState />
  const r = resume.data
  const last = r.latestReview
  if (r.goalId !== goalId) return <p role="alert">Không thể khôi phục dữ liệu.</p>
  return (
    <div className="grid min-w-0 gap-4 [overflow-wrap:anywhere]">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h2>{goal.data.title}</h2>
        <a className="underline" href={`/plan?goalId=${goalId}`}>
          Xem kế hoạch
        </a>
        <a className="underline" href={`/evidence?goalId=${goalId}`}>
          Xem minh chứng
        </a>
      </div>
      {r.hasRedactions && <p role="status">Một phần lịch sử không còn khả dụng.</p>}
      <section className="panel grid min-w-0 gap-3">
        <h2>Tiếp tục công việc</h2>
        {r.action && <p>Bước đang theo dõi · {r.action.task}</p>}
        {last ? (
          <div className="grid gap-2 rounded-lg bg-muted p-3">
            <strong>Tổng kết gần nhất · {observations[last.observation]}</strong>
            {last.reflection && <p className="whitespace-pre-wrap">{last.reflection}</p>}
            {last.obstacles && <p>Trở ngại · {last.obstacles}</p>}
            {last.evidenceRevisionId && <p>Minh chứng · {last.evidenceRevisionId}</p>}
            {!!last.resultIds.length && <p>Kết quả · {last.resultIds.join(', ')}</p>}
          </div>
        ) : (
          <p>Chưa có tổng kết khả dụng.</p>
        )}
        {r.draft && <p>Bản nháp đã lưu · {r.draft.text}</p>}
        <strong>{choices[r.nextStep.choice]}</strong>
        <p>{r.nextStep.reason}</p>
        {message && <p role="status">{message}</p>}
        {plan.isError && !plan.data ? (
          <Button onClick={() => void plan.refetch()}>Tải lại kế hoạch</Button>
        ) : (
          plan.data &&
          (editing ? (
            <ReviewForm
              key={r.draft?.draftId ?? 'new'}
              goalId={goalId}
              plan={plan.data}
              draft={r.draft}
              refresh={refresh}
              close={(saved) => {
                edit(false)
                notify(saved ? 'Đã lưu tổng kết. Kế hoạch được giữ nguyên.' : '')
              }}
            />
          ) : (
            <Button
              className="justify-self-start"
              onClick={() => {
                notify('')
                edit(true)
              }}
            >
              Viết tổng kết
            </Button>
          ))
        )}
      </section>
      <section className="panel grid min-w-0 gap-3">
        <h2>Hoạt động gần đây</h2>
        {history.isError ? (
          <ErrorState retry={() => void history.refetch()} />
        ) : history.isPending ? (
          <LoadingState />
        ) : !history.data.items.length ? (
          <p>Chưa có hoạt động.</p>
        ) : (
          <ol>
            {history.data.items.map((e) => (
              <Event key={e.eventId} event={e} />
            ))}
          </ol>
        )}
        <div className="flex flex-wrap gap-2">
          {cursor && (
            <Button variant="outline" onClick={() => setCursor(undefined)}>
              Mới nhất
            </Button>
          )}
          {history.isSuccess && history.data.nextCursor && (
            <Button onClick={() => setCursor(history.data.nextCursor ?? undefined)}>
              Xem cũ hơn
            </Button>
          )}
        </div>
      </section>
    </div>
  )
}
function Event({ event: e }: { event: HistoryEvent }) {
  return (
    <li className="grid gap-1 border-t py-3">
      <span className="description">{formatDate(e.occurredAt)}</span>
      {e.kind === 'redacted' ? (
        <p>Nội dung không còn khả dụng.</p>
      ) : (
        <>
          <strong>{kinds[e.kind]}</strong>
          <p>{e.summary}</p>
          {e.planRevisionId && <p className="description">Kế hoạch · {e.planRevisionId}</p>}
          {comparisons[e.comparison] && <p>{comparisons[e.comparison]}</p>}
        </>
      )}
    </li>
  )
}
