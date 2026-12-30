import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import type { Goal } from '@/api/generated/uc01-goals'
import {
  getListPublishedCriteriaQueryKey,
  listPublishedCriteria,
  type PublishedCriterion,
} from '@/api/generated/uc07-catalog'
import { Facts } from '@/components/common'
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
export function Catalog({
  goal,
  initialVersion,
  onAttached,
}: {
  goal?: Goal
  initialVersion?: string
  onAttached?: (version: string) => void
}) {
  const [term, setTerm] = useState('')
  const [version, select] = useState(initialVersion ?? '')
  const query = usePublishedCatalog()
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
        type="search"
        className="max-w-md"
        aria-label="Tìm tiêu chí"
        placeholder="Tìm theo tên, mã hoặc lĩnh vực"
        value={term}
        onChange={(e) => setTerm(e.target.value)}
      />
      {!current || !c ? (
        <p className="panel">Không có tiêu chí phù hợp.</p>
      ) : (
        <div className="goals">
          <div className="panel list goal-choices">
            {rows.map((row) => (
              <button
                type="button"
                className="rounded-lg"
                key={row.criterionVersionId}
                aria-pressed={row === current}
                onClick={() => select(row.criterionVersionId)}
              >
                <span className="min-w-0">
                  <strong>{row.content.title}</strong>
                  <span className="description">
                    {row.content.domain}, phiên bản {row.versionLabel}
                  </span>
                </span>
              </button>
            ))}
          </div>
          <article key={current.criterionVersionId} className="panel grid min-w-0 gap-4">
            <div>
              <h2>{c.title}</h2>
              <p className="description">
                {current.code}, phiên bản {current.versionLabel}
              </p>
            </div>
            <p>{c.goalContext}</p>
            <section className="grid gap-3 border-t pt-4">
              <h3 className="text-base font-semibold">Cần thể hiện được</h3>
              {c.conditions.map((r) => (
                <div key={r.ref}>
                  <strong>
                    {r.ref}. {r.title}
                  </strong>
                  <p>{r.text}</p>
                </div>
              ))}
            </section>
            <section className="border-t pt-4">
              <Facts
                items={[
                  ['Minh chứng được chấp nhận', c.acceptedEvidence],
                  ['Không thể kết luận', c.inferenceLimits],
                  ['Nên biết trước', c.prerequisites.join('; ')],
                  ['Có thể làm thêm', c.optionalEnrichments.join('; ')],
                  [
                    'Độ sâu nhiệm vụ',
                    `${c.taskDepth}, do dự án xác định và không phải mức năng lực`,
                  ],
                ]}
              />
            </section>
            <details className="border-t pt-2">
              <summary className="font-semibold">Mức hỗ trợ và ví dụ</summary>
              <Facts
                items={[
                  ...Object.entries(support).map(([k, label]): [string, string] => [
                    label,
                    c.supportAnchors[k as keyof typeof support],
                  ]),
                  ...c.examples.map((e, i): [string, string] => [
                    `Ví dụ ${i + 1}: ${examples[e.kind].toLocaleLowerCase('vi')}`,
                    e.text,
                  ]),
                ]}
              />
            </details>
            <details className="border-t pt-2">
              <summary className="font-semibold">Nguồn và lý do điều chỉnh</summary>
              <p className="mt-2">{c.adaptationRationale}</p>
              {c.sources.map((s) => (
                <div key={s.title + s.locator} className="mt-3">
                  <strong>
                    {s.claim === 'source_backed' ? 'Theo nguồn' : 'Dự án điều chỉnh'}:
                  </strong>{' '}
                  {s.url?.startsWith('https://') ? (
                    <a className="underline" href={s.url} target="_blank" rel="noreferrer">
                      {s.title}
                    </a>
                  ) : (
                    s.title
                  )}
                  <p className="text-muted-foreground">
                    {[s.version, s.locator, s.accessedOn, s.reuseStatus].filter(Boolean).join('; ')}
                  </p>
                </div>
              ))}
            </details>
            <Attach
              onAttached={onAttached}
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

export function usePublishedCatalog() {
  return useQuery({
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
}
