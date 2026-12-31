import { useQuery } from '@tanstack/react-query'
import { Dialog } from 'radix-ui'
import { type ReactNode, useState } from 'react'
import type { Goal } from '@/api/generated/uc01-goals'
import {
  type Assessment,
  getListGoalAssessmentsQueryKey,
  listGoalAssessments,
} from '@/api/generated/uc03-assessments'
import { env } from '@/app/config'
import { Status, type Tone } from '@/components/common'
import { Button } from '@/components/ui'
import { ModalBody, ModalContent } from '@/components/ui/modal'
import { useConditionNames } from '@/features/criteria/condition-names'
import { useRevisionNames } from '@/features/evidence/revision-names'
import { Planning } from '@/features/planning'
import { formatDateTime } from '@/lib/date'
import { useDispute } from './dispute'
import { Findings } from './findings'
import { assessmentSource } from './model-origin'

const support = {
  supported: 'Có minh chứng',
  partial: 'Một phần',
  insufficient: 'Chưa đủ minh chứng',
  conflicting: 'Minh chứng mâu thuẫn',
}
const supportTone: Record<keyof typeof support, Tone> = {
  supported: 'good',
  partial: 'warn',
  insufficient: 'warn',
  conflicting: 'warn',
}
const age = {
  current: null,
  stale: 'Cần đánh giá lại vì dữ liệu đã thay đổi.',
  historical: 'Kết quả cũ, chỉ để xem lại.',
}
const finding = {
  supported: 'Có căn cứ',
  unmet: 'Chưa đạt',
  missing: 'Thiếu minh chứng',
  conflicting: 'Mâu thuẫn',
}
const findingTone: Record<keyof typeof finding, Tone> = {
  supported: 'good',
  unmet: 'warn',
  missing: 'warn',
  conflicting: 'warn',
}
const origin = {
  reviewed: 'Liên kết bạn đã duyệt',
  provisional: 'Liên kết chưa duyệt',
  direct: null,
}
function summary(a: Assessment) {
  const labels = [...new Set(a.criteria.map((c) => support[c.support]))].join(', ')
  return `${formatDateTime(a.createdAt)}, ${labels.toLocaleLowerCase('vi')}`
}

export function History({
  goal,
  target,
  standalone,
  evidenceRevisionId,
  criterionVersionId,
}: {
  goal: Goal
  target?: string
  standalone?: boolean
  evidenceRevisionId?: string
  criterionVersionId?: string
}) {
  const [selected, select] = useState(target)
  const query = useQuery({
    queryKey: [...getListGoalAssessmentsQueryKey(goal.id), { target }],
    staleTime: 0,
    refetchOnWindowFocus: true,
    queryFn: async ({ signal }) => {
      const rows: Assessment[] = []
      const seen = new Set<string>()
      let cursor: string | undefined
      do {
        const page = await listGoalAssessments(goal.id, { cursor, limit: 100 }, undefined, signal)
        rows.push(...page.items)
        cursor = page.nextCursor ?? undefined
        if (cursor && seen.has(cursor)) throw Error('Repeated cursor')
        if (cursor) seen.add(cursor)
      } while (cursor)
      return rows
    },
  })
  const retry = (
    <Button variant="outline" onClick={() => void query.refetch()}>
      Tải lại lịch sử
    </Button>
  )
  if (query.isError)
    return (
      <>
        <p role="alert">Không thể đọc lịch sử đánh giá.</p>
        {retry}
      </>
    )
  if (query.isPending) return <p role="status">Đang đọc lịch sử…</p>
  if (!query.data.length && !target)
    return (
      <>
        <p>Chưa có đánh giá nào cho mục tiêu này.</p>
        {!standalone && env.VITE_ENABLE_PLANNING === 'true' && (
          <Planning goalId={goal.id} goal={goal} />
        )}
      </>
    )
  const item = selected
    ? query.data.find((a) => a.assessmentId === selected)
    : evidenceRevisionId
      ? query.data.find((a) => a.evidenceRevisionIds.includes(evidenceRevisionId))
      : criterionVersionId
        ? query.data.find((a) =>
            a.criteria.some((c) => c.criterionVersionId === criterionVersionId),
          )
        : query.data[0]
  if (!item && evidenceRevisionId)
    return <p role="status">Chưa có nhận định cho phiên bản minh chứng này.</p>
  const picker = (
    <label className="grid min-w-0 gap-2">
      Lịch sử đánh giá
      <select
        className="filter w-full"
        value={item?.assessmentId ?? ''}
        onChange={(e) => select(e.target.value)}
      >
        {!item && <option value="">Chọn kết quả</option>}
        {query.data.map((a) => (
          <option key={a.assessmentId} value={a.assessmentId}>
            {summary(a)}
          </option>
        ))}
      </select>
    </label>
  )
  if (standalone && item)
    return (
      <Dialog.Root>
        <Findings
          key={item.assessmentId}
          item={item}
          goal={goal}
          criterionVersionId={criterionVersionId}
        />
        <Results
          key={`details-${item.assessmentId}`}
          item={item}
          goal={goal}
          historyControls={
            <>
              {picker}
              {query.data.length > 1 && (
                <Comparison current={item} options={query.data} goal={goal} />
              )}
            </>
          }
        />
      </Dialog.Root>
    )
  return (
    <>
      {picker}
      {item && (
        <a
          className="underline"
          href={
            '/assessments?' +
            new URLSearchParams({ goalId: goal.id, assessmentId: item.assessmentId })
          }
        >
          Xem nhận định
        </a>
      )}
      {item ? (
        <>
          {query.data.length > 1 && (
            <Comparison
              key={`compare-${item.assessmentId}`}
              current={item}
              options={query.data}
              goal={goal}
            />
          )}
          <Results key={item.assessmentId} item={item} goal={goal} />
        </>
      ) : (
        <>
          <p role="alert">
            {criterionVersionId && !selected
              ? 'Chưa có nhận định cho phiên bản tiêu chí này.'
              : 'Kết quả chưa khả dụng.'}
          </p>
          {retry}
        </>
      )}
    </>
  )
}

function Comparison({
  current,
  options,
  goal,
}: {
  current: Assessment
  options: Assessment[]
  goal: Goal
}) {
  const nameOf = useConditionNames(goal)
  const [id, choose] = useState('')
  const other = options.find((a) => a.assessmentId === id)
  const same = (a: string[], b: string[]) => a.length === b.length && a.every((v) => b.includes(v))
  const differences = other
    ? [
        current.goalRevisionId !== other.goalRevisionId && 'phiên bản mục tiêu',
        (current.methodVersion !== other.methodVersion ||
          current.modelOrigin !== other.modelOrigin) &&
          'phương pháp',
        !same(
          current.criteria.map((c) => c.criterionVersionId),
          other.criteria.map((c) => c.criterionVersionId),
        ) && 'phiên bản tiêu chí',
        !same(current.evidenceRevisionIds, other.evidenceRevisionIds) && 'phạm vi minh chứng',
        !same(current.mappingDecisionIds, other.mappingDecisionIds) && 'quyết định đối chiếu',
      ].filter(Boolean)
    : []
  return (
    <section className="grid min-w-0 gap-3 rounded-xl border p-4">
      <label className="grid min-w-0 gap-2">
        So sánh với lần đánh giá khác
        <select className="filter w-full" value={id} onChange={(e) => choose(e.target.value)}>
          <option value="">Chọn lần đánh giá</option>
          {options
            .filter((a) => a.assessmentId !== current.assessmentId)
            .map((a) => (
              <option key={a.assessmentId} value={a.assessmentId}>
                {summary(a)}
              </option>
            ))}
        </select>
      </label>
      {other && (
        <>
          {differences.length ? (
            <p role="status">
              Khác {differences.join(', ')}. Không thể kết luận tiến bộ từ hai kết quả này.
            </p>
          ) : (
            <p>Cùng phạm vi và phương pháp. Kết quả chỉ phản ánh bài làm đã chọn.</p>
          )}
          {current.criteria.map((c) => {
            const match = other.criteria.find((v) => v.criterionVersionId === c.criterionVersionId)
            return (
              <div className="grid gap-2 border-t pt-3" key={c.criterionVersionId}>
                <strong>
                  {criterionTitle(goal, c.criterionVersionId)} ({c.criterionVersionId})
                </strong>
                <p>Lần đang xem: {support[c.support]}</p>
                {match ? (
                  <>
                    <p>Lần so sánh: {support[match.support]}</p>
                    {c.conditions.map((row) => {
                      const before = match.conditions.find(
                        (r) => r.conditionRef === row.conditionRef,
                      )
                      return (
                        <p key={row.conditionRef}>
                          <strong>
                            {nameOf(c.criterionVersionId, row.conditionRef)} ({row.conditionRef})
                          </strong>
                          <br />
                          {before ? finding[before.finding] : 'Không có'} → {finding[row.finding]}
                        </p>
                      )
                    })}
                  </>
                ) : (
                  <p>Không có cùng phiên bản tiêu chí.</p>
                )}
              </div>
            )
          })}
        </>
      )}
    </section>
  )
}

function criterionTitle(goal: Goal, versionId: string) {
  return goal.criteria.find((p) => p.criterionVersionId === versionId)?.title ?? 'Tiêu chí đã gỡ'
}

function Results({
  item,
  goal,
  historyControls,
}: {
  item: Assessment
  goal: Goal
  historyControls?: ReactNode
}) {
  const evidenceName = useRevisionNames(goal.id, item.evidenceRevisionIds)
  const nameOf = useConditionNames(goal)
  // Keep the draft and submission state alive when the dialog closes.
  const dispute = useDispute(item, historyControls ? goal.id : undefined)
  const content = (
    <>
      <div className="grid gap-1 text-sm text-muted-foreground">
        <p>
          Đánh giá lúc {formatDateTime(item.createdAt)}. Người chấm:{' '}
          {assessmentSource(item.modelOrigin)}.
        </p>
        <p>Minh chứng đã dùng: {item.evidenceRevisionIds.map(evidenceName).join('; ')}.</p>
        <p>
          Phiên bản mục tiêu {item.goalRevisionId} · {item.methodVersion}
        </p>
        <p>Minh chứng · {item.evidenceRevisionIds.join(', ')}</p>
        <p>Quyết định · {item.mappingDecisionIds.join(', ') || 'Không có'}</p>
        {item.goalRevisionId !== goal.revisionId && (
          <p>Mục tiêu đã được sửa sau lần đánh giá này.</p>
        )}
        <p>Kết quả chỉ phản ánh phạm vi đã chọn, không xác định trình độ.</p>
      </div>
      {item.criteria.map((c) => (
        <section key={c.criterionVersionId} className="grid min-w-0 gap-3 rounded-xl border p-4">
          <div className="flex flex-wrap items-start justify-between gap-2">
            <h3 className="min-w-0 flex-1 basis-60 text-base font-semibold">
              {criterionTitle(goal, c.criterionVersionId)} ·{' '}
              {
                goal.criteria.find((p) => p.criterionVersionId === c.criterionVersionId)
                  ?.versionLabel
              }{' '}
              ({c.criterionVersionId})
            </h3>
            <Status tone={supportTone[c.support]}>{support[c.support]}</Status>
          </div>
          {age[c.currentness] && <p role="status">{age[c.currentness]}</p>}
          <p>{c.explanation}</p>
          {c.unresolvedQuestion && <p className="font-medium">{c.unresolvedQuestion}</p>}
          <p className="text-sm text-muted-foreground">{c.limitation}</p>
          <div>
            {c.conditions.map((r) => (
              <details key={r.conditionRef} className="border-t">
                <summary className="py-2 font-medium">
                  <span className="min-w-0 flex-1">
                    {nameOf(c.criterionVersionId, r.conditionRef)} ({r.conditionRef})
                  </span>
                  <Status tone={findingTone[r.finding]}>{finding[r.finding]}</Status>
                </summary>
                <div className="pb-4 md:pl-6">
                  <p>{r.reason}</p>
                  {r.citations.map((q) => (
                    <blockquote
                      className="quote"
                      key={[q.evidenceRevisionId, q.start, q.end, q.mappingDecisionId].join(':')}
                    >
                      {q.excerpt}
                      <footer className="description">
                        Trích từ {evidenceName(q.evidenceRevisionId)} · {q.evidenceRevisionId} · [
                        {q.start}, {q.end}]
                        {origin[q.mappingStatus] && `. ${origin[q.mappingStatus]}`}
                      </footer>
                    </blockquote>
                  ))}
                </div>
              </details>
            ))}
          </div>
        </section>
      ))}
      {dispute}
    </>
  )
  if (historyControls)
    return (
      <ModalContent
        title="Chi tiết và phản biện"
        className="findings max-w-2xl bg-card [&>div:first-child]:border-b"
        focusField={false}
      >
        <ModalBody className="gap-4 pt-5">
          {historyControls}
          {content}
        </ModalBody>
      </ModalContent>
    )
  return (
    <>
      {content}
      {env.VITE_ENABLE_PLANNING === 'true' && <Planning goalId={goal.id} item={item} goal={goal} />}
    </>
  )
}
