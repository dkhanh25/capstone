import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import type { Goal } from '@/api/generated/uc01-goals'
import {
  type Assessment,
  getListGoalAssessmentsQueryKey,
  listGoalAssessments,
} from '@/api/generated/uc03-assessments'
import { env } from '@/app/config'
import { Button } from '@/components/ui'
import { Planning } from '@/features/planning'
import { formatDate } from '@/lib/date'
import { Dispute } from './dispute'

const support = {
  supported: 'Có minh chứng',
  partial: 'Một phần',
  insufficient: 'Chưa đủ minh chứng',
  conflicting: 'Minh chứng mâu thuẫn',
}
const age = { current: 'Hiện tại', stale: 'Cần xem lại', historical: 'Lịch sử' }
const finding = {
  supported: 'Có căn cứ',
  unmet: 'Chưa đạt',
  missing: 'Thiếu minh chứng',
  conflicting: 'Mâu thuẫn',
}
const origin = { reviewed: 'Đã duyệt', provisional: 'Tạm thời', direct: 'Trực tiếp' }

export function History({ goal, target }: { goal: Goal; target?: string }) {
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
        {env.VITE_ENABLE_PLANNING === 'true' && <Planning goalId={goal.id} />}
      </>
    )
  const item = selected ? query.data.find((a) => a.assessmentId === selected) : query.data[0]
  return (
    <>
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
              {formatDate(a.createdAt)} · {a.assessmentId}
            </option>
          ))}
        </select>
      </label>
      {item ? (
        <Results key={item.assessmentId} item={item} goal={goal} />
      ) : (
        <>
          <p role="alert">Kết quả chưa khả dụng.</p>
          {retry}
        </>
      )}
    </>
  )
}

function Results({ item, goal }: { item: Assessment; goal: Goal }) {
  return (
    <>
      <div className="rounded-lg bg-muted p-3">
        <p>
          Phiên bản mục tiêu {item.goalRevisionId} · {item.methodVersion} · {item.modelOrigin}
        </p>
        <p>Minh chứng · {item.evidenceRevisionIds.join(', ')}</p>
        <p>Quyết định · {item.mappingDecisionIds.join(', ') || 'Không có'}</p>
        <p>Kết quả chỉ phản ánh phạm vi đã chọn, không xác định trình độ.</p>
      </div>
      {item.criteria.map((c) => {
        const pin = goal.criteria.find((p) => p.criterionVersionId === c.criterionVersionId)
        return (
          <section key={c.criterionVersionId} className="grid min-w-0 gap-2 rounded-xl border p-4">
            <h3 className="font-semibold">
              {pin?.title ?? 'Tiêu chí'} · {pin?.versionLabel} ({c.criterionVersionId})
            </h3>
            <strong>
              {support[c.support]} · {age[c.currentness]}
            </strong>
            <p>{c.explanation}</p>
            <p>{c.limitation}</p>
            {c.unresolvedQuestion && <p>{c.unresolvedQuestion}</p>}
            {c.conditions.map((r) => (
              <details key={r.conditionRef} className="border-t py-2">
                <summary className="cursor-pointer font-medium">
                  {r.conditionRef} · {finding[r.finding]}
                </summary>
                <p>{r.reason}</p>
                {r.citations.map((q) => (
                  <blockquote
                    className="mt-2 rounded-lg bg-muted p-3 whitespace-pre-wrap"
                    key={[q.evidenceRevisionId, q.start, q.end, q.mappingDecisionId].join(':')}
                  >
                    {q.excerpt}
                    <footer className="description">
                      {q.evidenceRevisionId} · [{q.start}, {q.end}) · {origin[q.mappingStatus]}
                    </footer>
                  </blockquote>
                ))}
              </details>
            ))}
          </section>
        )
      })}
      <Dispute item={item} />
      {env.VITE_ENABLE_PLANNING === 'true' && <Planning goalId={goal.id} item={item} />}
    </>
  )
}
