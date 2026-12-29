import { Link } from '@tanstack/react-router'
import {
  ArrowUpRight,
  Check,
  FileText,
  Minus,
  NotebookPen,
  SquareCode,
  TriangleAlert,
} from 'lucide-react'
import type { Goal } from '@/api/generated/uc01-goals'
import { useListEvidence } from '@/api/generated/uc02-evidence'
import { useListGoalAssessments } from '@/api/generated/uc03-assessments'
import { env } from '@/app/config'
import { ErrorState, LoadingState } from '@/components/feedback'
import { useConditionNames } from '@/features/criteria/condition-names'
import { kinds } from '@/features/evidence/model'
import { formatDate, formatDateTime } from '@/lib/date'

const findings = {
  supported: 'Có căn cứ',
  missing: 'Thiếu minh chứng',
  unmet: 'Chưa đạt',
  conflicting: 'Mâu thuẫn',
}
const origins = { current: '', stale: ', cần đánh giá lại', historical: ', kết quả cũ' }

export function RecentWork({ goal }: { goal: Goal }) {
  const search = { goalId: goal.id }
  const evidence = useListEvidence(goal.id, { limit: 3 })
  const enabled = env.VITE_ENABLE_ASSESSMENTS === 'true'
  const history = useListGoalAssessments(goal.id, { limit: 1 }, { query: { enabled } })
  const assessment = history.data?.items[0]
  const criterion = assessment?.criteria[0]
  const needsTarget = !criterion && !goal.criteria.some((c) => c.role === 'target' && c.title)
  const pin = goal.criteria.find((c) => c.criterionVersionId === criterion?.criterionVersionId)
  const nameOf = useConditionNames(goal)
  const visible = criterion?.conditions.slice(0, 3) ?? []
  return (
    <div className={enabled ? 'work-ledger' : 'min-w-0'}>
      <section className="work-column">
        <div className="work-heading">
          <h2>Minh chứng gần đây</h2>
          <Link to="/evidence" search={search}>
            Xem tất cả minh chứng
          </Link>
        </div>
        {evidence.isPending ? (
          <LoadingState />
        ) : evidence.isError ? (
          <ErrorState retry={() => void evidence.refetch()} />
        ) : !evidence.data.items.length ? (
          <p className="ledger-note">Chưa có minh chứng trong mục này.</p>
        ) : (
          <ul>
            {evidence.data.items.map((item) => {
              const Icon =
                item.sourceKind === 'practice'
                  ? SquareCode
                  : item.sourceKind === 'reflection'
                    ? NotebookPen
                    : FileText
              return (
                <li key={item.id} className="work-row">
                  <Icon aria-hidden className="work-file" strokeWidth={1.4} />
                  <div className="min-w-0">
                    <h3>{item.title}</h3>
                    <p>
                      {kinds[item.sourceKind]}, cập nhật {formatDate(item.updatedAt)}
                    </p>
                  </div>
                  {item.inUse && <span className="work-status">Đã dùng để đánh giá</span>}
                </li>
              )
            })}
          </ul>
        )}
      </section>
      {enabled && (
        <section className="work-column">
          <div className="work-heading">
            <h2>Nhận định</h2>
            <Link
              to={needsTarget ? '/criteria' : criterion ? '/assessments' : '/evidence'}
              search={search}
            >
              {needsTarget ? 'Chọn tiêu chí' : criterion ? 'Xem căn cứ' : 'Chọn minh chứng'}
              <ArrowUpRight aria-hidden size={15} />
            </Link>
          </div>
          {history.isPending ? (
            <LoadingState />
          ) : history.isError ? (
            <ErrorState retry={() => void history.refetch()} />
          ) : !criterion ? (
            <p className="ledger-note">
              <strong className="block text-ring">Chưa đủ căn cứ</strong>
              {needsTarget
                ? 'Gắn tiêu chí với vai trò Mục tiêu để AI biết cần kiểm tra gì trong bài của bạn.'
                : 'Chọn bài làm và tiêu chí bạn muốn đánh giá trong trang Minh chứng.'}
            </p>
          ) : (
            <>
              <div className="assessment-caption">
                <h3>{pin?.title ?? 'Tiêu chí đã đánh giá'}</h3>
                <p>
                  {assessment && `Lúc ${formatDateTime(assessment.createdAt)}`}
                  {origins[criterion.currentness]}
                </p>
              </div>
              <ul>
                {visible.map((c) => {
                  const Icon =
                    c.finding === 'supported'
                      ? Check
                      : c.finding === 'conflicting'
                        ? TriangleAlert
                        : Minus
                  return (
                    <li className="condition-line" key={c.conditionRef}>
                      <span className="min-w-0 flex-1">
                        {nameOf(criterion.criterionVersionId, c.conditionRef)}
                      </span>
                      <span className="shrink-0 text-muted-foreground">{findings[c.finding]}</span>
                      <Icon size={18} data-finding={c.finding} aria-hidden />
                    </li>
                  )
                })}
              </ul>
            </>
          )}
        </section>
      )}
    </div>
  )
}
