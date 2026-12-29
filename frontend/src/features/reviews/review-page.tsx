import { useQueryClient } from '@tanstack/react-query'
import { useEffect, useState } from 'react'
import { useGetGoal } from '@/api/generated/uc01-goals'
import {
  getListGoalHistoryQueryKey,
  type HistoryEvent,
  useGetGoalResume,
  useListGoalHistory,
} from '@/api/generated/uc06-reviews'
import { Facts, PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { useRevisionNames } from '@/features/evidence/revision-names'
import { GoalSwitcher } from '@/features/goals'
import { usePlan } from '@/features/planning'
import { formatDateTime } from '@/lib/date'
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
        <div className="panel grid justify-items-start gap-3">
          <p>Chọn một mục tiêu để xem tổng kết và lịch sử.</p>
          <Button asChild>
            <a href="/goals">Chọn mục tiêu</a>
          </Button>
        </div>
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
  const cited = resume.data?.latestReview?.evidenceRevisionId
  const evidenceName = useRevisionNames(goalId, cited ? [cited] : [])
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
        <GoalSwitcher goalId={goalId} path="/history" />
      </div>
      {r.hasRedactions && <p role="status">Một phần lịch sử không còn khả dụng.</p>}
      <section className="panel grid min-w-0 gap-3">
        <h2>{choices[r.nextStep.choice]}</h2>
        <p>{r.nextStep.reason}</p>
        <Facts
          items={[
            ['Bước đang theo dõi', r.action?.task],
            ['Bản nháp đã lưu', r.draft?.text],
          ]}
        />
        {last ? (
          <div className="grid gap-2 rounded-lg bg-muted p-3">
            <strong>
              Tổng kết gần nhất: {observations[last.observation].toLocaleLowerCase('vi')}
            </strong>
            <Facts
              items={[
                ['Điều đã học', last.reflection],
                ['Trở ngại', last.obstacles],
                ['Minh chứng', last.evidenceRevisionId && evidenceName(last.evidenceRevisionId)],
                [
                  'Kết quả bước',
                  last.resultIds.length ? `${last.resultIds.length} kết quả đã ghi` : null,
                ],
              ]}
            />
          </div>
        ) : (
          <p className="text-muted-foreground">Bạn chưa viết tổng kết nào.</p>
        )}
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
    <li className="grid gap-1 border-t py-3 sm:grid-cols-[9rem_1fr]">
      <time className="text-muted-foreground" dateTime={e.occurredAt}>
        {formatDateTime(e.occurredAt)}
      </time>
      {e.kind === 'redacted' ? (
        <p>Nội dung không còn khả dụng.</p>
      ) : (
        <div className="min-w-0">
          <strong>{kinds[e.kind]}</strong>
          {e.summary !== kinds[e.kind] && <p>{e.summary}</p>}
          {comparisons[e.comparison] && (
            <p className="text-muted-foreground">{comparisons[e.comparison]}</p>
          )}
        </div>
      )}
    </li>
  )
}
