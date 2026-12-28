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
import { assessmentSource } from '@/features/assessments'
import { kinds } from '@/features/evidence/model'

const findings = {
  supported: 'Có căn cứ',
  missing: 'Thiếu minh chứng',
  unmet: 'Chưa đạt',
  conflicting: 'Mâu thuẫn',
}
const origins = { current: 'Hiện tại', stale: 'Cần xem lại', historical: 'Lịch sử' }

export function RecentWork({ goal }: { goal: Goal }) {
  const search = { goalId: goal.id }
  const evidence = useListEvidence(goal.id, { limit: 3 })
  const enabled = env.VITE_ENABLE_ASSESSMENTS === 'true'
  const history = useListGoalAssessments(goal.id, { limit: 1 }, { query: { enabled } })
  const assessment = history.data?.items[0]
  const criterion = assessment?.criteria[0]
  const pin = goal.criteria.find((c) => c.criterionVersionId === criterion?.criterionVersionId)
  const visible = criterion?.conditions.slice(0, 3) ?? []
  return (
    <div className={enabled ? 'work-ledger' : 'min-w-0'}>
      <section className="work-column">
        <div className="work-heading">
          <h2>Minh chứng gần đây</h2>
          <Link to="/evidence" search={search}>
            Xem tất cả <ArrowUpRight aria-hidden size={15} />
          </Link>
        </div>
        {evidence.isPending ? (
          <LoadingState />
        ) : evidence.isError ? (
          <ErrorState retry={() => void evidence.refetch()} />
        ) : !evidence.data.items.length ? (
          <p className="ledger-note">
            Sau khi bạn ghi minh chứng, ba bản cập nhật gần nhất sẽ xuất hiện ở đây.
          </p>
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
                      {kinds[item.sourceKind]} · Bản {item.revisionNo} ·{' '}
                      {new Date(item.updatedAt).toLocaleDateString('vi-VN')}
                    </p>
                  </div>
                  <span className="work-status" data-used={item.inUse}>
                    {item.inUse ? 'Đang dùng' : 'Đã lưu'}
                  </span>
                </li>
              )
            })}
          </ul>
        )}
      </section>
      {enabled && (
        <section className="work-column">
          <div className="work-heading">
            <h2>Đánh giá gần nhất</h2>
            <Link to="/evidence" search={search}>
              Xem căn cứ <ArrowUpRight aria-hidden size={15} />
            </Link>
          </div>
          {history.isPending ? (
            <LoadingState />
          ) : history.isError ? (
            <ErrorState retry={() => void history.refetch()} />
          ) : !criterion ? (
            <p className="ledger-note">
              Chọn minh chứng và tiêu chí mục tiêu trong trang Minh chứng để bắt đầu đánh giá.
            </p>
          ) : (
            <>
              <div className="assessment-caption">
                <h3>{pin?.title ?? 'Tiêu chí đã đánh giá'}</h3>
                <p>
                  {origins[criterion.currentness]} ·{' '}
                  {assessment && <>{assessmentSource(assessment.modelOrigin)} · </>}
                  {new Date(assessment?.createdAt ?? '').toLocaleDateString('vi-VN')}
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
                      <strong>{c.conditionRef}</strong> <span>{findings[c.finding]}</span>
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
