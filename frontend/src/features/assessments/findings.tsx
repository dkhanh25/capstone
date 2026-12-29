import { ArrowRight, ArrowUpRight, Check, ChevronDown, FileCode2, Minus, X } from 'lucide-react'
import { Dialog } from 'radix-ui'
import { type ReactNode, useState } from 'react'
import type { Goal } from '@/api/generated/uc01-goals'
import type { Assessment } from '@/api/generated/uc03-assessments'
import { env } from '@/app/config'
import { Button } from '@/components/ui'
import { usePublishedCatalog } from '@/features/criteria'
import { Planning } from '@/features/planning'
import { SourceCard } from './source-card'
import { useSources } from './use-sources'

const support = {
  partial: 'Hỗ trợ một phần',
  supported: 'Có minh chứng',
  insufficient: 'Chưa đủ minh chứng',
  conflicting: 'Minh chứng mâu thuẫn',
}
const finding = {
  supported: 'Có căn cứ',
  missing: 'Thiếu minh chứng',
  conflicting: 'Mâu thuẫn',
  unmet: 'Chưa đạt',
}
const planning = env.VITE_ENABLE_PLANNING === 'true'

function Popup({
  title,
  trigger,
  children,
}: {
  title: string
  trigger: ReactNode
  children: ReactNode
}) {
  return (
    <Dialog.Root>
      <Dialog.Trigger asChild>{trigger}</Dialog.Trigger>
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 z-50 bg-black/30 backdrop-blur-[3px]" />
        <Dialog.Content
          aria-describedby={undefined}
          className="fixed top-1/2 left-1/2 z-50 grid max-h-[88dvh] w-[calc(100%-28px)] max-w-lg -translate-1/2 gap-5 overflow-auto rounded-[14px] bg-card p-[19px] shadow-xl [overflow-wrap:anywhere] md:p-6"
        >
          <div className="flex items-center justify-between border-b pb-4">
            <Dialog.Title className="text-[22px]">{title}</Dialog.Title>
            <Dialog.Close className="-mr-3 grid size-10 place-items-center" aria-label="Đóng">
              <X size={20} />
            </Dialog.Close>
          </div>
          {children}
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}

type Props = { item: Assessment; goal: Goal; details: ReactNode; criterionVersionId?: string }
export function Findings({ item, goal, details, criterionVersionId }: Props) {
  const [version, setVersion] = useState(criterionVersionId)
  const result = item.criteria.find((c) => c.criterionVersionId === version) ?? item.criteria[0]
  const sources = useSources(goal.id, item.evidenceRevisionIds)
  const catalog = usePublishedCatalog()
  const [open, setOpen] = useState<string | null>()
  const [priority, setPriority] = useState<string>()
  const [expanded, setExpanded] = useState(false)
  if (!result) return <p>Không có tiêu chí trong kết quả này.</p>
  const id = result.criterionVersionId
  const pin = goal.criteria.find((c) => c.criterionVersionId === id)
  const published = catalog.data?.find((c) => c.criterionVersionId === id)
  const label = published?.code ?? id
  const active =
    open === undefined
      ? result.conditions.find((r) => r.finding !== 'supported')
      : result.conditions.find((r) => r.conditionRef === open)
  const gap = active?.gapId
  const sourceId = active?.citations[0]?.evidenceRevisionId ?? item.evidenceRevisionIds[0]
  const selected = sourceId ? sources.data?.[sourceId] : undefined
  const evidence = `/evidence?goalId=${encodeURIComponent(goal.id)}`
  return (
    <>
      {item.criteria.length > 1 && (
        <select
          className="filter w-full"
          aria-label="Tiêu chí nhận định"
          value={id}
          onChange={(e) => {
            setVersion(e.target.value)
            setOpen(undefined)
          }}
        >
          {item.criteria.map((c) => (
            <option key={c.criterionVersionId} value={c.criterionVersionId}>
              {goal.criteria.find((p) => p.criterionVersionId === c.criterionVersionId)?.title ??
                c.criterionVersionId}
            </option>
          ))}
        </select>
      )}
      {result.currentness !== 'current' && (
        <p role="status" className="rounded-lg bg-muted p-3">
          {result.currentness === 'stale' ? 'Cần xem lại' : 'Lịch sử'} · Kết quả phản ánh các phiên
          bản đã chọn khi đánh giá.
        </p>
      )}
      <div className="goals">
        <div className="grid min-w-0 gap-4 max-[960px]:order-last">
          {sources.isError ? (
            <div className="panel grid gap-3">
              <p role="alert">Không tải được phiên bản minh chứng đã chọn.</p>
              <Button variant="outline" onClick={() => void sources.refetch()}>
                Tải lại minh chứng
              </Button>
            </div>
          ) : sources.isPending ? (
            <p role="status">Đang tải minh chứng…</p>
          ) : (
            item.evidenceRevisionIds.map((key) => {
              const source = sources.data[key]
              return source ? (
                <SourceCard
                  key={key}
                  source={source}
                  citations={active?.citations.filter((q) => q.evidenceRevisionId === key) ?? []}
                />
              ) : (
                <p key={key} className="panel">
                  Không tìm thấy phiên bản {key}.
                </p>
              )
            })
          )}
        </div>
        <section className="panel grid gap-4 md:gap-5" aria-label="Nhận định theo tiêu chí">
          <div className="flex flex-wrap items-center justify-between gap-2 text-[13px] text-muted-foreground">
            {published ? (
              <a
                className="flex items-center gap-1"
                href={`/criteria?${new URLSearchParams({ goalId: goal.id, criterionVersionId: id, assessmentId: item.assessmentId })}`}
              >
                {label}
                <ArrowUpRight size={14} />
              </a>
            ) : (
              <span>{label}</span>
            )}
            <span
              className={
                result.support === 'supported'
                  ? 'rounded bg-muted px-2 py-1 text-xs'
                  : 'finding-alert rounded px-2 py-1 text-xs'
              }
            >
              ● {support[result.support]}
            </span>
          </div>
          <h2 className="max-md:max-w-[200px]">
            {published?.content.title ?? pin?.title ?? `Tiêu chí ${id}`}
          </h2>
          {selected && (
            <a
              className="flex items-center gap-1.5 py-2 text-[13px] font-medium text-muted-foreground min-[961px]:hidden"
              href={`#source-${selected.revisionId}`}
            >
              <FileCode2 size={16} />
              {selected.title} · v{selected.revisionNo}
              <ChevronDown size={14} />
            </a>
          )}
          <div className="grid gap-[7px]">
            {result.conditions.map((row) => {
              const title = published?.content.conditions.find(
                (c) => c.ref === row.conditionRef,
              )?.title
              const yes = row.finding === 'supported'
              const shown = active === row
              return (
                <div className="finding-row" key={row.conditionRef} data-open={shown}>
                  <button
                    type="button"
                    aria-expanded={shown}
                    onClick={() => setOpen(shown ? null : row.conditionRef)}
                    className="flex min-h-14 w-full items-center gap-2 px-3 py-2 text-left font-medium md:min-h-[58px]"
                  >
                    {yes ? (
                      <Check
                        className="size-[18px] shrink-0 rounded-full bg-[#383a33] p-0.5 text-white"
                        aria-hidden
                      />
                    ) : (
                      <Minus
                        className="finding-alert size-[19px] shrink-0 rounded-full border border-current p-0.5"
                        aria-hidden
                      />
                    )}
                    <span>
                      {row.conditionRef} · {title ?? finding[row.finding]}
                      {title && <span className="sr-only"> · {finding[row.finding]}</span>}
                    </span>
                    <ChevronDown
                      aria-hidden
                      size={16}
                      className={`ml-auto shrink-0 ${shown ? 'rotate-180' : ''}`}
                    />
                  </button>
                  {shown && (
                    <div className="grid gap-3 px-3 pb-3 leading-[23px] text-[#494b43]">
                      <p>{row.reason}</p>
                      {row.citations.map((q) => (
                        <blockquote
                          key={[q.evidenceRevisionId, q.start, q.end].join(':')}
                          className="ml-1 border-l-[3px] border-[#85877c] bg-card px-4 py-3 text-[13px] leading-5 whitespace-pre-wrap"
                        >
                          {q.excerpt}
                        </blockquote>
                      ))}
                      {!yes && (
                        <div className="finding-alert rounded-lg p-4 text-[13px] leading-[22px]">
                          {finding[row.finding]}. {result.limitation}
                        </div>
                      )}
                    </div>
                  )}
                </div>
              )
            })}
          </div>
          {gap && (
            <div className="flex flex-wrap gap-2">
              {planning && result.currentness === 'current' && (
                <Button className="flex-1 max-md:text-[13px]" onClick={() => setPriority(gap)}>
                  Chọn làm ưu tiên
                </Button>
              )}
              <Popup
                title="Tình huống"
                trigger={
                  <Button className="flex-1 max-md:text-[13px]" variant="outline">
                    Xem tình huống
                  </Button>
                }
              >
                <p>{result.explanation}</p>
                {result.unresolvedQuestion && <p>{result.unresolvedQuestion}</p>}
                {published?.content.examples.map((e) => (
                  <p key={e.kind + e.text}>
                    <strong>
                      Ví dụ ·{' '}
                      {e.kind === 'sufficient'
                        ? 'Đầy đủ'
                        : e.kind === 'missing'
                          ? 'Còn thiếu'
                          : 'Mâu thuẫn'}
                    </strong>
                    <br />
                    {e.text}
                  </p>
                ))}
              </Popup>
            </div>
          )}
          <div className="flex flex-wrap items-center justify-between gap-2">
            <Button asChild>
              <a href={`/plan?goalId=${encodeURIComponent(goal.id)}`}>
                Xem kế hoạch <ArrowRight />
              </a>
            </Button>
            <Popup
              title="Rà soát liên kết"
              trigger={
                <Button variant="ghost" className="text-[13px] text-muted-foreground">
                  Kiểm tra liên kết
                </Button>
              }
            >
              {item.evidenceRevisionIds.map((key) => {
                const source = sources.data?.[key]
                const refs = result.conditions
                  .filter((r) => r.citations.some((q) => q.evidenceRevisionId === key))
                  .map((r) => r.conditionRef)
                return (
                  <div key={key} className="grid gap-5">
                    <strong>{source ? `${source.title} · v${source.revisionNo}` : key}</strong>
                    <p className="leading-[23px]">
                      {refs.length
                        ? 'Phiên bản này được trích dẫn cho ' +
                          refs.join(', ') +
                          ' của ' +
                          label +
                          '.'
                        : `Không có trích dẫn từ phiên bản này cho ${label}.`}
                    </p>
                  </div>
                )
              })}
              <p className="text-sm text-muted-foreground">
                Đây là kết quả đã lưu. Để thay đổi phạm vi đánh giá, hãy chọn lại minh chứng.
              </p>
              <Button asChild className="justify-self-start">
                <a href={evidence}>Chọn minh chứng</a>
              </Button>
            </Popup>
          </div>
        </section>
      </div>
      <div className={gap ? 'order-[-1] grid gap-4' : 'grid gap-4'}>
        <Button
          variant="outline"
          className="w-full max-w-[370px]"
          aria-expanded={expanded}
          onClick={() => setExpanded(!expanded)}
        >
          Xem chi tiết và phản biện
        </Button>
        <div hidden={!expanded}>
          <div className="panel grid gap-4">{details}</div>
        </div>
      </div>
      {priority && (
        <Dialog.Root
          open
          onOpenChange={(v) => {
            if (!v) setPriority(undefined)
          }}
        >
          <Dialog.Portal>
            <Dialog.Overlay className="fixed inset-0 z-50 bg-black/30 backdrop-blur-sm" />
            <Dialog.Content
              aria-describedby={undefined}
              className="fixed top-1/2 left-1/2 z-50 max-h-[88dvh] w-[calc(100%-28px)] max-w-xl -translate-1/2 overflow-auto rounded-xl bg-card p-5"
            >
              <div className="flex items-center justify-between pb-3">
                <Dialog.Title>Chọn làm ưu tiên</Dialog.Title>
                <Dialog.Close aria-label="Đóng">
                  <X />
                </Dialog.Close>
              </div>
              <Planning goalId={goal.id} item={item} goal={goal} focusGap={priority} />
            </Dialog.Content>
          </Dialog.Portal>
        </Dialog.Root>
      )}
    </>
  )
}
