import {
  Check,
  ChevronRight,
  FileText,
  History,
  Link2,
  NotebookPen,
  Pencil,
  Plus,
} from 'lucide-react'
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
import { EmptyState, Facts, PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { ModalBody, ModalContent } from '@/components/ui/modal'
import { Sheet } from '@/components/ui/sheet'
import { MappingPanel, type SelectedSource, type Step } from '@/features/mapping'
import { DeleteData } from '@/features/privacy'
import { formatDate } from '@/lib/date'
import { useWorkspace } from '@/stores'
import { kinds, params, type Search } from '../../model'
import { EvidenceEditor } from './evidence-editor'
import { evidenceModal } from './evidence-modal'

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
  const [sources, setSources] = useState<SelectedSource[]>([])
  function remove(id: string) {
    setSources((prev) => prev.filter((s) => s.revisionId !== id))
  }
  const [selected, select] = useState<Pick<EvidenceSummary, 'id' | 'sourceKind'>>()
  const [editing, edit] = useState<Evidence | 'new'>()
  const [savedItem, setSavedItem] = useState<Evidence>()
  const [analyzing, analyze] = useState(false)
  function begin(source: EvidenceRevision, evidenceId: string) {
    setSources([{ ...source, evidenceId }])
    select(undefined)
    setStep('sources')
    analyze(true)
  }
  const [step, setStep] = useState<Step>('sources')
  const active = selected
  const filter =
    search.inUse === undefined && !search.sourceKind
      ? 'all'
      : search.inUse === true && !search.sourceKind
        ? 'used'
        : search.sourceKind === 'reflection' && search.inUse === undefined
          ? 'reflection'
          : undefined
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
      <span id="evidence-workspace" />
      <div className="mb-4 flex flex-wrap items-center justify-between gap-2 sm:mb-6">
        <h1>Minh chứng</h1>
        <Button
          variant="outline"
          className="h-10 bg-card max-sm:px-2 max-sm:text-xs"
          onClick={() => edit('new')}
        >
          <Plus aria-hidden />
          Thêm minh chứng
        </Button>
      </div>
      <div>
        <fieldset
          aria-label="Bộ lọc minh chứng"
          className="mb-4 grid grid-cols-3 rounded-xl bg-muted p-1"
        >
          {(
            [
              ['all', 'Tất cả'],
              ['used', 'Đang dùng'],
              ['reflection', 'Tự phản ánh'],
            ] as const
          ).map(([key, label]) => (
            <button
              key={key}
              type="button"
              aria-pressed={filter === key}
              className="h-9 rounded-lg text-[13px] font-medium hover:bg-card/60 aria-pressed:bg-card aria-pressed:text-ring aria-pressed:shadow-sm aria-pressed:ring-1 aria-pressed:ring-border"
              onClick={() =>
                change(
                  key === 'used'
                    ? { goalId, inUse: true }
                    : key === 'reflection'
                      ? { goalId, sourceKind: 'reflection' }
                      : { goalId },
                )
              }
            >
              {label}
            </button>
          ))}
        </fieldset>
        {list.isPending ? (
          <LoadingState />
        ) : list.isError ? (
          <ErrorState
            expired={list.error.response?.status === 401}
            retry={() => void list.refetch()}
          />
        ) : !list.data.items.length ? (
          <EmptyState>
            {filter !== 'all' || search.cursor
              ? 'Chưa có minh chứng phù hợp.'
              : 'Chọn “Thêm minh chứng” để ghi lại bài làm, phần bạn đã thực hiện và kết quả quan sát được.'}
          </EmptyState>
        ) : (
          <div className="divide-y rounded-[14px] border bg-card px-[18px] py-[18px] shadow-xs sm:px-6 sm:py-6">
            {list.data.items.map((item) => {
              const chosen = sources.some((s) => s.revisionId === item.revisionId)
              const Icon = item.sourceKind === 'reflection' ? NotebookPen : FileText
              return (
                <button
                  type="button"
                  key={item.id}
                  id={`source-${item.revisionId}`}
                  aria-haspopup="dialog"
                  onClick={() => {
                    select(item)
                  }}
                  className="flex min-h-[72px] w-full items-center gap-3 text-left hover:bg-muted/60 sm:min-h-[78px] sm:gap-4 sm:px-2"
                >
                  <Icon
                    className="shrink-0 text-muted-foreground"
                    size={32}
                    strokeWidth={1.1}
                    aria-hidden
                  />
                  <span className="mr-auto grid min-w-0 gap-1">
                    <strong className="font-semibold [overflow-wrap:anywhere]">{item.title}</strong>
                    <span className="text-xs text-muted-foreground">
                      {kinds[item.sourceKind]}　/　v{item.revisionNo}　/　
                      {formatDate(item.updatedAt)}
                    </span>
                  </span>
                  <span className="flex shrink-0 items-center gap-2 text-xs max-sm:sr-only">
                    {chosen ? (
                      <strong className="text-foreground">Đã chọn</strong>
                    ) : item.inUse ? (
                      <Link2 aria-hidden className="text-ring" size={14} />
                    ) : (
                      <Check aria-hidden size={14} />
                    )}
                    {!chosen && (item.inUse ? 'Đang dùng' : 'Đã lưu')}
                  </span>
                  <ChevronRight size={15} className="shrink-0 text-muted-foreground" aria-hidden />
                </button>
              )
            })}
          </div>
        )}
        <details className="mt-4 text-sm text-muted-foreground" open={!filter || undefined}>
          <summary className="w-fit cursor-pointer">Bộ lọc khác</summary>
          <div className="mt-2 flex flex-wrap gap-3">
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
              <option value="">Mọi nguồn</option>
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
              <option value="">Đã dùng hoặc chưa</option>
              <option value="true">Đã dùng để đánh giá</option>
              <option value="false">Chưa dùng</option>
            </select>
          </div>
        </details>
        {savedItem && (
          <Sheet
            open
            onOpenChange={(open) => {
              if (!open) setSavedItem(undefined)
            }}
          >
            <ModalContent title="Đã lưu minh chứng" className={evidenceModal}>
              <ModalBody className="gap-[18px] pt-[18px]">
                <div
                  role="status"
                  className="grid gap-1 rounded-lg bg-[#e6eee4] p-4 text-[13px] text-[#345a3c]"
                >
                  <h3 className="font-semibold">
                    {savedItem.current.title} · v{savedItem.current.revisionNo}
                  </h3>
                  <p>
                    {kinds[savedItem.sourceKind]} đã được lưu riêng.
                    {enabled && ' Bạn có thể chọn nguồn cho lượt phân tích tiếp theo.'}
                  </p>
                  {savedItem.sourceKind === 'reported_opinion' && (
                    <p>Ý kiến do bạn thuật lại, chưa xác minh với người nhận xét.</p>
                  )}
                </div>
                <div className="flex flex-wrap gap-3">
                  <Button
                    onClick={() => {
                      if (enabled) begin(savedItem.current, savedItem.id)
                      else select(savedItem)
                      setSavedItem(undefined)
                    }}
                  >
                    Chọn phiên bản
                  </Button>
                  <Button variant="outline" onClick={() => setSavedItem(undefined)}>
                    Về danh sách
                  </Button>
                </div>
              </ModalBody>
            </ModalContent>
          </Sheet>
        )}
        {active && !editing && (
          <Sheet
            open
            onOpenChange={(open) => {
              if (!open) select(undefined)
            }}
          >
            <Revisions
              key={active.id}
              item={active}
              goalTitle={goal.data.title}
              findings={
                env.VITE_ENABLE_ASSESSMENTS === 'true' &&
                list.data?.items.some((e) => e.id === active.id && e.inUse)
                  ? `/assessments?goalId=${encodeURIComponent(goalId)}`
                  : undefined
              }
              edit={edit}
              pick={enabled ? (r) => begin(r, active.id) : undefined}
            />
          </Sheet>
        )}
        <div className="mt-4 flex justify-end gap-2 empty:hidden">
          {search.cursor && (
            <Button variant="outline" onClick={() => change({ ...search, cursor: undefined })}>
              Trang đầu
            </Button>
          )}
          {list.data?.nextCursor && (
            <Button
              variant="outline"
              onClick={() => change({ ...search, cursor: list.data.nextCursor ?? undefined })}
            >
              Tiếp theo
            </Button>
          )}
        </div>
      </div>
      {enabled && analyzing && (
        <MappingPanel
          close={() => {
            analyze(false)
            setSources([])
            setStep('sources')
          }}
          updateSources={setSources}
          goal={goal.data}
          sources={sources}
          remove={remove}
          step={step}
          change={setStep}
        />
      )}
      {editing && (
        <EvidenceEditor
          initial={editing === 'new' ? undefined : editing}
          goalId={goalId}
          close={(saved) => {
            edit(undefined)
            if (saved) {
              if (editing !== 'new')
                setSources((prev) =>
                  prev.map((source) =>
                    source.evidenceId === saved.id
                      ? { ...saved.current, evidenceId: saved.id }
                      : source,
                  ),
                )
              select(undefined)
              setSavedItem(saved)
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
  goalTitle,
  findings,
  pick,
}: {
  goalTitle: string
  findings?: string
  pick?: (r: EvidenceRevision) => void
  item: Pick<EvidenceSummary, 'id' | 'sourceKind'>
  edit: (e: Evidence) => void
}) {
  const [cursor, setCursor] = useState<string>()
  const [revisionId, setRevisionId] = useState<string>()
  const query = useListEvidenceRevisions(item.id, { cursor })
  const current = query.data?.items.find((r) => r.revisionId === revisionId) ?? query.data?.items[0]
  const latest = current?.revisionId === query.data?.currentRevisionId
  return (
    <ModalContent title={current?.title ?? 'Chi tiết minh chứng'} className={evidenceModal}>
      <ModalBody className="gap-[18px] pt-[18px]">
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
            <div className="flex items-center gap-3 text-[13px]">
              <span className="rounded-lg bg-muted p-2.5">
                <FileText size={20} aria-hidden />
              </span>
              <div>
                <strong>
                  {kinds[item.sourceKind]} · v{current.revisionNo}
                </strong>
                <p className="text-muted-foreground">
                  {formatDate(current.createdAt)} · {goalTitle}
                </p>
              </div>
            </div>
            {query.data.items.length > 1 && (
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
                      {r.revisionId === query.data.currentRevisionId ? ' (mới nhất)' : ''}
                    </option>
                  ))}
                </select>
              </label>
            )}
            {item.sourceKind === 'reported_opinion' && (
              <p className="font-medium">
                Ý kiến do bạn thuật lại, chưa xác minh với người nhận xét.
              </p>
            )}
            {item.sourceKind === 'reflection' && <p>Đây là tự phản ánh của bạn.</p>}
            <div className="whitespace-pre-wrap border-l-[3px] border-[#ed490d] bg-muted px-4 py-3 text-[13px] leading-relaxed">
              {current.text}
            </div>
            {current.contribution && (
              <div className="text-[13px]">
                <strong>Đóng góp</strong>
                <p>{current.contribution}</p>
              </div>
            )}
            {(current.sourceRef || current.observedAt || current.referenceUrl) && (
              <Facts
                items={[
                  ['Nguồn hoặc người nhận xét', current.sourceRef],
                  ['Ngày thực hiện', current.observedAt && formatDate(current.observedAt)],
                  ['Liên kết tham khảo (chưa xác minh)', current.referenceUrl],
                ]}
              />
            )}
            {!latest && pick && <p>Chỉ bản mới nhất mới dùng để đánh giá được.</p>}
            <div className="flex flex-wrap gap-3">
              {latest && (
                <Button
                  variant="outline"
                  onClick={() =>
                    edit({
                      id: item.id,
                      current,
                      etag: query.data.etag,
                      sourceKind: item.sourceKind,
                    })
                  }
                >
                  <Pencil aria-hidden />
                  Chỉnh sửa
                </Button>
              )}
              {latest && findings && (
                <Button asChild>
                  <a
                    href={`${findings}&evidenceRevisionId=${encodeURIComponent(current.revisionId)}`}
                  >
                    Xem nhận định
                  </a>
                </Button>
              )}
              {latest && pick && (
                <Button variant={findings ? 'outline' : 'default'} onClick={() => pick(current)}>
                  Chọn để phân tích
                </Button>
              )}
            </div>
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
            <DeleteData
              target={{ scope: 'evidence', targetId: item.id }}
              label={`“${current.title}” và tất cả phiên bản`}
            />
          </>
        ) : (
          <p>Không tìm thấy phiên bản.</p>
        )}
      </ModalBody>
    </ModalContent>
  )
}
