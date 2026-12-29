import { Link } from '@tanstack/react-router'
import { Archive, ArrowUp, Ellipsis } from 'lucide-react'
import { useEffect } from 'react'
import { type Goal, type GoalSummary, useGetGoal } from '@/api/generated/uc01-goals'
import { Iteration } from '@/components/common/iteration'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { formatDate } from '@/lib/date'
import { useWorkspace } from '@/stores'
import { useGoalTransition } from '../../../use-goal-transition'

const actions = {
  active: { event: 'pause', label: 'Tạm dừng', state: 'Đang thực hiện' },
  paused: { event: 'resume', label: 'Tiếp tục', state: 'Tạm dừng' },
  closed: { event: 'reopen', label: 'Mở lại', state: 'Đã đóng' },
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
  // The HTTP client associates each ETag with the original response object.
  const detail = useGetGoal(id, { query: { structuralSharing: false } })
  useEffect(() => {
    if (!detail.isPending) onReady()
  }, [detail.isPending, onReady])
  const goal = detail.data
  const { tag, transition, busy, submit } = useGoalTransition(id, goal, detail.isFetching)
  const status = transition.error?.response?.status
  const expired = status === 401 || detail.error?.response?.status === 401
  const select = useWorkspace((state) => state.select)
  const readableId = expired || detail.isError ? undefined : (summary?.id ?? goal?.id)
  useEffect(() => {
    select(readableId)
    return () => select()
  }, [readableId, select])
  const action = goal && actions[goal.state]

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
          <span className="sr-only">Chọn mục tiêu khác</span> <ArrowUp size={16} aria-hidden />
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
          <p>
            Thời gian mỗi lần làm việc ·{' '}
            <span>
              {goal.minutesPerSession ? `${goal.minutesPerSession} phút` : 'Chưa xác định'}
            </span>
          </p>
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
          <div className="goal-buttons flex flex-wrap gap-2">
            <Button variant="outline" disabled={busy} onClick={() => edit(goal)}>
              Chỉnh mục tiêu
            </Button>
            <Button variant="outline" disabled={busy} onClick={() => submit(action.event)}>
              {action.label}
            </Button>
            <details className="goal-more">
              <summary
                title="Thông tin và thao tác khác"
                aria-label="Thông tin và thao tác khác"
                className="grid size-10 cursor-pointer place-items-center rounded-lg hover:bg-muted"
              >
                <Ellipsis size={18} />
              </summary>
              <div className="grid gap-4 pt-3">
                <div className="flex flex-wrap items-center gap-2 text-xs">
                  <span>Bản sửa đổi {goal.revisionNo}</span>
                  <strong className="goal-state" data-state={goal.state}>
                    {action.state}
                  </strong>
                  <span className="text-muted-foreground">
                    Cập nhật {formatDate(goal.updatedAt)}
                  </span>
                </div>
                <dl className="grid gap-3">
                  <div>
                    <dt className="text-sm text-muted-foreground">Bối cảnh</dt>
                    <dd>{goal.skillContext ?? 'Chưa xác định'}</dd>
                  </div>
                </dl>
                <div className="border-y py-4">
                  <h3 className="font-semibold">Tiêu chí</h3>
                  {goal.criteria.length ? (
                    <ul className="grid gap-3 pt-2">
                      {goal.criteria.map((c) => (
                        <li key={c.criterionVersionId}>
                          {c.title ?? 'Nội dung không còn khả dụng'}
                          <span className="description">
                            {c.role === 'target' ? 'Tiêu chí chính' : 'Khám phá'},{' '}
                            {c.scope === 'personal' ? 'cá nhân' : 'bộ chung'}, phiên bản{' '}
                            {c.versionLabel}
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
                {goal.state !== 'closed' && (
                  <Button variant="outline" disabled={busy} onClick={() => submit('close')}>
                    <Archive aria-hidden />
                    Đóng mục tiêu
                  </Button>
                )}
              </div>
            </details>
          </div>
          {transition.isPending && <span role="status">Đang cập nhật…</span>}
        </>
      )}
    </section>
  )
}
