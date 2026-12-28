import { ChevronRight, FileText, History, Pencil, Plus } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useGetGoal } from '@/api/generated/uc01-goals'
import {
  type Evidence,
  type EvidenceRevision,
  type EvidenceSummary,
  SourceKind,
  useListEvidence,
  useListEvidenceRevisions,
} from '@/api/generated/uc02-evidence'
import { env } from '@/app/config'
import { EmptyState, PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { GoalSwitcher } from '@/features/goals'
import { MappingPanel } from '@/features/mapping'
import { DeleteData } from '@/features/privacy'
import { formatDate } from '@/lib/date'
import { useWorkspace } from '@/stores'
import { kinds, params, type Search } from '../../model'
import { EvidenceEditor } from './evidence-editor'

type Props = { search: Search; change: (next: Search) => void }
export function EvidencePage({ search, change }: Props) {
  const id = search.goalId
  if (!id)
    return (
      <>
        <PageHeader title="Minh chứng" />
        <div className="panel grid justify-items-start gap-4">
          <p>Chọn một mục tiêu để xem và thêm minh chứng.</p>
          <Button asChild>
            <a href="/goals">Chọn mục tiêu</a>
          </Button>
        </div>
      </>
    )
  return <GoalEvidence key={id} goalId={id} search={search} change={change} />
}
function GoalEvidence({ goalId, search, change }: Props & { goalId: string }) {
  const goal = useGetGoal(goalId, { query: { structuralSharing: false } })
  const list = useListEvidence(goalId, params(search), { query: { enabled: goal.isSuccess } })
  const enabled = env.VITE_ENABLE_MAPPING === 'true' || env.VITE_ENABLE_ASSESSMENTS === 'true'
  const [sources, setSources] = useState<EvidenceRevision[]>([])
  function remove(id: string) {
    setSources((prev) => prev.filter((s) => s.revisionId !== id))
  }
  const [selected, select] = useState<string>()
  const [editing, edit] = useState<Evidence | 'new'>()
  const active = list.data?.items.find((e) => e.id === selected) ?? list.data?.items[0]
  const choose = useWorkspace((s) => s.select)
  useEffect(() => {
    if (goal.data) choose(goalId)
  }, [choose, goalId, goal.data])
  if (goal.isPending) return <LoadingState />
  if (goal.isError)
    return (
      <ErrorState expired={goal.error.response?.status === 401} retry={() => void goal.refetch()} />
    )
  return (
    <>
      <a
        href={`/goals?goalId=${goalId}`}
        className="mb-2 hidden text-sm text-muted-foreground hover:underline md:inline-block"
      >
        ← Mục tiêu
      </a>
      <span id="evidence-workspace" />
      <PageHeader title="Minh chứng">
        <Button onClick={() => edit('new')}>
          <Plus aria-hidden />
          Thêm minh chứng
        </Button>
      </PageHeader>
      <div className="mb-5 flex flex-wrap items-center gap-3">
        <strong className="mr-auto [overflow-wrap:anywhere]">{goal.data.title}</strong>
        <GoalSwitcher goalId={goalId} path="/evidence" />
        <select
          className="filter"
          aria-label="Lọc loại nguồn"
          value={search.sourceKind ?? ''}
          onChange={(e) =>
            change({
              ...search,
              sourceKind: (e.target.value || undefined) as SourceKind | undefined,
              cursor: undefined,
            })
          }
        >
          <option value="">Tất cả nguồn</option>
          {Object.values(SourceKind).map((k) => (
            <option key={k} value={k}>
              {kinds[k]}
            </option>
          ))}
        </select>
        <select
          className="filter"
          aria-label="Lọc theo sử dụng"
          value={String(search.inUse ?? '')}
          onChange={(e) =>
            change({
              ...search,
              inUse: e.target.value === '' ? undefined : e.target.value === 'true',
              cursor: undefined,
            })
          }
        >
          <option value="">Tất cả trạng thái</option>
          <option value="true">Đang dùng</option>
          <option value="false">Chưa dùng</option>
        </select>
      </div>
      {list.isPending ? (
        <LoadingState />
      ) : list.isError ? (
        <ErrorState
          expired={list.error.response?.status === 401}
          retry={() => void list.refetch()}
        />
      ) : !active ? (
        <EmptyState>
          {search.sourceKind || search.inUse !== undefined || search.cursor
            ? 'Chưa có minh chứng phù hợp.'
            : 'Chọn “Thêm minh chứng” để ghi lại bài làm, phần bạn đã thực hiện và kết quả quan sát được.'}
        </EmptyState>
      ) : (
        <div className="goals">
          <div className="panel list">
            {list.data.items.map((item) => (
              <button
                type="button"
                key={item.id}
                onClick={() => select(item.id)}
                className="rounded-lg aria-pressed:bg-muted"
                aria-pressed={active.id === item.id}
              >
                <span className="target">
                  <FileText aria-hidden size={19} />
                </span>
                <span className="min-w-0">
                  <strong>{item.title}</strong>
                  <span className="description">
                    {kinds[item.sourceKind]} · Bản {item.revisionNo}
                    {item.inUse ? ' · Đang dùng' : ''}
                  </span>
                </span>
                <ChevronRight className="ml-auto shrink-0" size={16} aria-hidden />
              </button>
            ))}
          </div>
          <Revisions
            key={active.revisionId}
            item={active}
            edit={edit}
            selectSource={
              enabled
                ? (r) => (
                    <label className="flex items-center gap-2">
                      <input
                        type="checkbox"
                        checked={sources.some((s) => s.revisionId === r.revisionId)}
                        onChange={(e) =>
                          e.target.checked
                            ? setSources((prev) => [...prev, r])
                            : remove(r.revisionId)
                        }
                      />
                      Chọn bản này để đối chiếu
                    </label>
                  )
                : undefined
            }
          />
        </div>
      )}
      <div className="mt-4 flex justify-end gap-2">
        {search.cursor && (
          <Button variant="outline" onClick={() => change({ ...search, cursor: undefined })}>
            Trang đầu
          </Button>
        )}
        {list.data?.nextCursor && (
          <Button onClick={() => change({ ...search, cursor: list.data.nextCursor ?? undefined })}>
            Tiếp theo
          </Button>
        )}
      </div>
      {enabled && !list.isError && (
        <MappingPanel
          key={goal.data.revisionId}
          goal={goal.data}
          sources={sources}
          remove={remove}
        />
      )}
      {editing && (
        <EvidenceEditor
          initial={editing === 'new' ? undefined : editing}
          goalId={goalId}
          close={(saved) => {
            edit(undefined)
            if (saved) {
              if (editing !== 'new') remove(editing.current.revisionId)
              select(saved.id)
              if (search.cursor || search.sourceKind || search.inUse !== undefined)
                change({ goalId })
            }
          }}
        />
      )}
    </>
  )
}
function Revisions({
  item,
  edit,
  selectSource,
}: {
  selectSource: ((r: EvidenceRevision) => React.ReactNode) | undefined
  item: EvidenceSummary
  edit: (e: Evidence) => void
}) {
  const [cursor, setCursor] = useState<string>()
  const [revisionId, setRevisionId] = useState<string>()
  const query = useListEvidenceRevisions(item.id, { cursor })
  const current = query.data?.items.find((r) => r.revisionId === revisionId) ?? query.data?.items[0]
  const latest = current?.revisionId === query.data?.currentRevisionId
  return (
    <section className="panel grid gap-4" aria-label="Chi tiết minh chứng">
      {query.isPending ? (
        <LoadingState />
      ) : query.isError ? (
        query.error.response?.status === 404 ? (
          <p role="alert">Minh chứng không khả dụng.</p>
        ) : (
          <ErrorState
            expired={query.error.response?.status === 401}
            retry={() => void query.refetch()}
          />
        )
      ) : current ? (
        <>
          <div className="flex flex-wrap items-center justify-between gap-2">
            <label className="flex items-center gap-2">
              <History aria-hidden size={16} />
              <span className="sr-only">Phiên bản minh chứng</span>
              <select
                className="filter"
                value={current.revisionId}
                onChange={(e) => setRevisionId(e.target.value)}
              >
                {query.data.items.map((r) => (
                  <option key={r.revisionId} value={r.revisionId}>
                    Bản {r.revisionNo}
                    {r.revisionId === query.data.currentRevisionId ? ' · Hiện tại' : ''}
                  </option>
                ))}
              </select>
            </label>
            {latest && (
              <Button
                variant="outline"
                size="sm"
                onClick={() =>
                  edit({ id: item.id, current, etag: query.data.etag, sourceKind: item.sourceKind })
                }
              >
                <Pencil aria-hidden />
                Chỉnh sửa
              </Button>
            )}
          </div>
          <div>
            <h2 id={`source-${current.revisionId}`}>{current.title}</h2>
            <DeleteData
              target={{ scope: 'evidence', targetId: item.id }}
              label={`Minh chứng và tất cả phiên bản · ${current.title}`}
            />
            <p className="description">
              {kinds[item.sourceKind]} · {formatDate(current.createdAt)}
            </p>
          </div>
          {item.sourceKind === 'reported_opinion' && (
            <p className="font-medium">
              Ý kiến do bạn thuật lại, chưa xác minh với người nhận xét.
            </p>
          )}
          {item.sourceKind === 'reflection' && <p>Đây là tự phản ánh của bạn.</p>}
          <div className="whitespace-pre-wrap rounded-lg bg-muted p-4 leading-relaxed">
            {current.text}
          </div>
          {latest ? selectSource?.(current) : selectSource && <p>Chọn bản hiện tại để đánh giá.</p>}
          <dl className="grid gap-3">
            {[
              ['Phần bạn đóng góp', current.contribution],
              ['Nguồn hoặc người nhận xét', current.sourceRef],
              ['Ngày thực hiện', current.observedAt],
              ['Liên kết tham khảo · chưa xác minh', current.referenceUrl],
            ].map(([label, value]) => (
              <div key={label}>
                <dt className="text-xs text-muted-foreground">{label}</dt>
                <dd>{value ?? 'Chưa rõ'}</dd>
              </div>
            ))}
          </dl>
          {cursor && (
            <Button
              variant="outline"
              onClick={() => {
                setCursor(undefined)
                setRevisionId(undefined)
              }}
            >
              Về bản hiện tại
            </Button>
          )}
          {query.data.nextCursor && (
            <Button
              variant="outline"
              onClick={() => {
                setCursor(query.data.nextCursor ?? undefined)
                setRevisionId(undefined)
              }}
            >
              Xem bản cũ hơn
            </Button>
          )}
        </>
      ) : (
        <p>Không tìm thấy phiên bản.</p>
      )}
    </section>
  )
}
