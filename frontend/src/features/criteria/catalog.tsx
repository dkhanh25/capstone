import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import type { Goal } from '@/api/generated/uc01-goals'
import {
  getListPublishedCriteriaQueryKey,
  listPublishedCriteria,
  type PublishedCriterion,
} from '@/api/generated/uc07-catalog'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Input } from '@/components/ui'
import { Attach } from './attach'

const support = {
  supported: 'Có minh chứng',
  partial: 'Một phần',
  insufficient: 'Chưa đủ',
  conflicting: 'Mâu thuẫn',
}
const examples = { sufficient: 'Đầy đủ', missing: 'Còn thiếu', conflicting: 'Mâu thuẫn' }
export function Catalog({ goal }: { goal?: Goal }) {
  const [term, setTerm] = useState('')
  const [version, select] = useState('')
  const query = useQuery({
    queryKey: [...getListPublishedCriteriaQueryKey(), 'all'],
    queryFn: async ({ signal }) => {
      const all: PublishedCriterion[] = []
      let cursor: string | undefined
      const seen = new Set<string>()
      do {
        const page = await listPublishedCriteria({ limit: 100, cursor }, undefined, signal)
        all.push(...page.items)
        cursor = page.nextCursor ?? undefined
        if (cursor && seen.has(cursor)) throw Error('Repeated cursor')
        if (cursor) seen.add(cursor)
      } while (cursor)
      return all
    },
  })
  if (query.isError) return <ErrorState retry={() => void query.refetch()} />
  if (query.isPending) return <LoadingState />
  const rows = query.data.filter((c) =>
    [c.code, c.content.title, c.content.domain]
      .join(' ')
      .toLocaleLowerCase('vi')
      .includes(term.trim().toLocaleLowerCase('vi')),
  )
  const current = rows.find((c) => c.criterionVersionId === version) ?? rows[0]
  const c = current?.content
  return (
    <>
      <Input
        aria-label="Tìm tiêu chí"
        placeholder="Tìm theo tên, mã hoặc lĩnh vực"
        value={term}
        onChange={(e) => setTerm(e.target.value)}
      />
      {!current || !c ? (
        <p className="panel">Không có tiêu chí phù hợp.</p>
      ) : (
        <div className="goals">
          <div className="panel grid min-w-0 content-start gap-2">
            {rows.map((row) => (
              <button
                type="button"
                className="grid min-w-0 gap-1 rounded-lg p-3 text-left aria-pressed:bg-muted"
                key={row.criterionVersionId}
                aria-pressed={row === current}
                onClick={() => select(row.criterionVersionId)}
              >
                <span className="description">
                  {row.code} · Bản {row.versionLabel}
                </span>
                <strong>{row.content.title}</strong>
                <span>{row.content.domain}</span>
              </button>
            ))}
          </div>
          <article key={current.criterionVersionId} className="panel grid min-w-0 gap-4">
            <p className="description">
              Đã công bố · {current.code} · Bản {current.versionLabel}
            </p>
            <h2>{c.title}</h2>
            <p>{c.goalContext}</p>
            <p>Độ sâu nhiệm vụ {c.taskDepth} do dự án xác định, không phải mức năng lực.</p>
            <h3 className="font-semibold">Điều kiện quan sát</h3>
            {c.conditions.map((r) => (
              <div key={r.ref}>
                <strong>
                  {r.ref} · {r.title}
                </strong>
                <p>{r.text}</p>
              </div>
            ))}
            <p>Minh chứng · {c.acceptedEvidence}</p>
            <p>Giới hạn · {c.inferenceLimits}</p>
            {!!c.prerequisites.length && (
              <p>Điều kiện tiên quyết · {c.prerequisites.join(' · ')}</p>
            )}
            {!!c.optionalEnrichments.length && (
              <p>Mở rộng tùy chọn · {c.optionalEnrichments.join(' · ')}</p>
            )}
            <details>
              <summary className="cursor-pointer font-semibold">Mức hỗ trợ và ví dụ</summary>
              {Object.entries(support).map(([k, label]) => (
                <p className="mt-2" key={k}>
                  <strong>{label}</strong> · {c.supportAnchors[k as keyof typeof support]}
                </p>
              ))}
              {c.examples.map((e) => (
                <p className="mt-2" key={e.kind + e.text}>
                  Ví dụ · {examples[e.kind]} · {e.text}
                </p>
              ))}
            </details>
            <details>
              <summary className="cursor-pointer font-semibold">Nguồn và lý do điều chỉnh</summary>
              <p className="mt-2">{c.adaptationRationale}</p>
              {c.sources.map((s) => (
                <div key={s.title + s.locator} className="mt-3">
                  <strong>{s.claim === 'source_backed' ? 'Theo nguồn' : 'Dự án điều chỉnh'}</strong>{' '}
                  ·{' '}
                  {s.url?.startsWith('https://') ? (
                    <a className="underline" href={s.url} target="_blank" rel="noreferrer">
                      {s.title}
                    </a>
                  ) : (
                    s.title
                  )}
                  <p>
                    {[s.version, s.locator, s.accessedOn, s.reuseStatus]
                      .filter(Boolean)
                      .join(' · ')}
                  </p>
                </div>
              ))}
            </details>
            <Attach
              goal={goal}
              scope="shared"
              id={current.criterionId}
              version={current.criterionVersionId}
              label={current.versionLabel}
            />
          </article>
        </div>
      )}
    </>
  )
}
