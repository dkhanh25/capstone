import { useQueryClient } from '@tanstack/react-query'
import { Link } from '@tanstack/react-router'
import { Archive, ArrowDown, Pause, Pencil, Play, RotateCcw } from 'lucide-react'
import { useEffect } from 'react'
import { responseHeaders } from '@/api'
import {
  type Goal,
  type GoalSummary,
  type GoalTransitionEvent,
  getGetGoalQueryKey,
  getListGoalsQueryKey,
  useGetGoal,
  useTransitionGoal,
} from '@/api/generated/uc01-goals'
import { Iteration } from '@/components/common/iteration'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { formatDate } from '@/lib/date'
import { useWorkspace } from '@/stores'

const actions = {
  active: { event: 'pause', label: 'Tạm dừng', icon: Pause, state: 'Đang thực hiện' },
  paused: { event: 'resume', label: 'Tiếp tục', icon: Play, state: 'Tạm dừng' },
  closed: { event: 'reopen', label: 'Mở lại', icon: RotateCcw, state: 'Đã đóng' },
} as const

export function GoalDetails({
  onReady,
  id,
  summary,
  edit,
}: {
  onReady: () => void
  id: string
  summary?: GoalSummary
  edit: (goal: Goal) => void
}) {
  const client = useQueryClient()
  // The HTTP client associates each ETag with the original response object.
  const detail = useGetGoal(id, { query: { structuralSharing: false } })
  const transition = useTransitionGoal({
    mutation: {
      onSettled: async (_, error) => {
        if (error?.response?.status === 401) return
        // A lost response can still mean the transition was committed.
        await Promise.all([
          client.invalidateQueries({ queryKey: getGetGoalQueryKey(id) }),
          client.invalidateQueries({ queryKey: getListGoalsQueryKey() }),
        ])
      },
    },
  })
  useEffect(() => {
    if (!detail.isPending) onReady()
  }, [detail.isPending, onReady])
  const goal = detail.data
  const tag = goal && responseHeaders(goal)?.etag
  const status = transition.error?.response?.status
  const expired = status === 401 || detail.error?.response?.status === 401
  const select = useWorkspace((state) => state.select)
  const readableId = expired || detail.isError ? undefined : (summary?.id ?? goal?.id)
  useEffect(() => {
    select(readableId)
    return () => select()
  }, [readableId, select])
  const action = goal && actions[goal.state]
  const busy = transition.isPending || detail.isFetching
  function submit(event: GoalTransitionEvent) {
    if (busy || typeof tag !== 'string') return
    transition.mutate({ id, data: { event }, headers: { 'If-Match': tag } })
  }
  return (
    <section
      className="goal-detail panel grid gap-5"
      aria-live="polite"
      id="selected-goal"
      tabIndex={-1}
      aria-label="Chi tiết mục tiêu"
    >
      <div className="goal-cover" data-state={goal?.state} key={id}>
        <Iteration />
        <h2 key={id} className="detail-title">
          {goal?.title ?? summary?.title ?? 'Chi tiết mục tiêu'}
        </h2>
      </div>
      {summary && (
        <button
          type="button"
          className="return-to-goals"
          onClick={() => {
            const chosen = document.querySelector<HTMLButtonElement>(
              '#goal-choices [aria-pressed="true"]',
            )
            chosen?.focus({ preventScroll: true })
            chosen?.scrollIntoView({
              block: 'center',
              behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches
                ? 'instant'
                : 'smooth',
            })
          }}
        >
          Chọn mục tiêu khác <ArrowDown size={16} aria-hidden />
        </button>
      )}
      {!summary && goal && (
        <p className="description">Mục tiêu này nằm ngoài danh sách đang hiển thị.</p>
      )}
      {detail.isPending ? (
        <LoadingState />
      ) : detail.error?.response?.status === 404 ? (
        <p role="alert">Không tìm thấy mục tiêu này. Hãy chọn mục tiêu khác trong danh sách.</p>
      ) : detail.isError || !goal || !action || !tag || expired ? (
        <ErrorState
          expired={expired}
          retry={() => {
            transition.reset()
            void detail.refetch()
          }}
        />
      ) : (
        <>
          <div className="flex flex-wrap items-center gap-3 text-sm">
            <strong className="goal-state" data-state={goal.state}>
              {action.state}
            </strong>
            <span className="text-muted-foreground">Cập nhật {formatDate(goal.updatedAt)}</span>
          </div>
          <dl className="grid gap-3">
            <div>
              <dt className="text-sm text-muted-foreground">Bối cảnh</dt>
              <dd>{goal.skillContext ?? 'Chưa ghi'}</dd>
            </div>
            <div>
              <dt className="text-sm text-muted-foreground">Thời gian mỗi lần làm việc</dt>
              <dd>{goal.minutesPerSession ? `${goal.minutesPerSession} phút` : 'Chưa ghi'}</dd>
            </div>
          </dl>
          <div className="border-t pt-4">
            <h3 className="font-semibold">Tiêu chí</h3>
            {goal.criteria.length ? (
              <ul className="grid gap-3 pt-2">
                {goal.criteria.map((c) => (
                  <li key={c.criterionVersionId}>
                    {c.title ?? 'Nội dung không còn khả dụng'}
                    <span className="description">
                      {c.role === 'target' ? 'Tiêu chí chính' : 'Khám phá'},{' '}
                      {c.scope === 'personal' ? 'cá nhân' : 'bộ chung'}, phiên bản {c.versionLabel}
                      {!c.selectable && '. Đã ngừng cho chọn mới'}
                    </span>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="description">
                Chưa có tiêu chí để đánh giá. Bạn vẫn có thể làm việc thủ công.
              </p>
            )}
          </div>
          {goal.state !== 'active' && (
            <p>Nhắc nhở đã dừng. Lịch sử và tiêu chí vẫn được giữ lại.</p>
          )}
          {transition.isError && (
            <p role="alert" className="text-destructive">
              {status === 409 || status === 412
                ? 'Mục tiêu đã thay đổi. Hãy kiểm tra trạng thái mới trước khi thao tác lại.'
                : 'Chưa xác nhận được thay đổi. Hãy kiểm tra trạng thái và thử lại nếu cần.'}
            </p>
          )}
          <div className="goal-links">
            <Button asChild variant="secondary">
              <Link to="/criteria" search={{ goalId: goal.id }}>
                Xem bộ tiêu chí
              </Link>
            </Button>
            <Button asChild variant="secondary">
              <Link to="/plan" search={{ goalId: goal.id }}>
                Xem kế hoạch
              </Link>
            </Button>
            <Button asChild variant="secondary">
              <Link to="/evidence" search={{ goalId: goal.id }}>
                Minh chứng{summary && ` (${summary.evidenceCount})`}
              </Link>
            </Button>
          </div>
          <div className="flex flex-wrap gap-2">
            <Button variant="outline" disabled={busy} onClick={() => edit(goal)}>
              <Pencil aria-hidden />
              Chỉnh sửa
            </Button>
            <Button
              variant={goal.state === 'active' ? 'outline' : 'default'}
              disabled={busy}
              onClick={() => submit(action.event)}
            >
              <action.icon aria-hidden />
              {action.label}
            </Button>
            {goal.state !== 'closed' && (
              <Button variant="outline" disabled={busy} onClick={() => submit('close')}>
                <Archive aria-hidden />
                Đóng mục tiêu
              </Button>
            )}
          </div>
          {transition.isPending && <span role="status">Đang cập nhật…</span>}
        </>
      )}
    </section>
  )
}
