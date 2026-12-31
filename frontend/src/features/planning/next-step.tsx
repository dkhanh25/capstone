import { useQuery, useQueryClient } from '@tanstack/react-query'
import { LoaderCircle } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import { useCreateAssessmentRun } from '@/api/generated/assessment'
import { useCancelInferenceRun } from '@/api/generated/uc03-cancel'
import { getListGoalSuggestionsQueryKey, type Suggestion } from '@/api/generated/uc05-progress'
import { Iteration } from '@/components/common/iteration'
import { Button } from '@/components/ui'
import { useAssessmentRun } from '@/features/assessments'
import { useIntent } from '@/lib/use-intent'
import { Draft } from './draft'
import {
  checkContext,
  findSuggestion,
  matchesScope,
  planRequest,
  type StepContext,
} from './suggestion'

type Ticket = { id: string; base: string | null; minutes: number; deadline: string }

// Only keep the server pointer and original plan boundary across navigation.
function readTicket(key: string): Ticket | undefined {
  try {
    const value = JSON.parse(sessionStorage.getItem(key) ?? 'null')
    if (
      typeof value?.id === 'string' &&
      (value.base === null || typeof value.base === 'string') &&
      Number.isInteger(value.minutes) &&
      Number.isFinite(Date.parse(value.deadline))
    )
      return value
  } catch {
    /* Private browsing may disable storage. */
  }
}
function remember(key: string, ticket?: Ticket) {
  try {
    if (ticket) sessionStorage.setItem(key, JSON.stringify(ticket))
    else sessionStorage.removeItem(key)
  } catch {
    /* In-memory review still works. */
  }
}

type Props = {
  context: StepContext
  onReview: (active: boolean) => void
  title: string
  latest: string | null | undefined
  refresh: () => Promise<void>
  manual: () => void
  obsolete: boolean
}
export function NextStep({ context, onReview, title, latest, refresh, manual, obsolete }: Props) {
  const { goalId, revision, priority, base } = context
  const storageKey = JSON.stringify(['plan-run', goalId, revision, priority.id])
  const [ticket, setTicket] = useState(() => readTicket(storageKey))
  const heading = useRef<HTMLHeadingElement>(null)
  const [requesting, setRequesting] = useState(false)
  const [issue, setIssue] = useState('')
  const [receipt, setReceipt] = useState<{ id: string; task: string }>()
  const client = useQueryClient()
  const admission = useCreateAssessmentRun()
  const cancel = useCancelInferenceRun()
  const intent = useIntent()
  const submitting = useRef(false)
  const status = useAssessmentRun(ticket?.id ?? '')
  const run = status.data
  const succeeded =
    run?.state === 'succeeded' &&
    'taskKind' in run &&
    run.taskKind === 'plan' &&
    run.id === ticket?.id
  const result = useQuery({
    queryKey: [...getListGoalSuggestionsQueryKey(goalId), priority.id, ticket?.id],
    enabled: succeeded && !receipt,
    retry: false,
    staleTime: 0,
    queryFn: async ({ signal }) => {
      if (!ticket) throw Error('Missing accepted run')
      return (await findSuggestion(goalId, priority, ticket.id, signal)) ?? null
    },
  })
  async function start() {
    if (submitting.current || obsolete || requesting) return
    submitting.current = true
    setRequesting(true)
    cancel.reset()
    onReview(true)
    setIssue('')
    admission.reset()
    const data = planRequest(context)
    try {
      const conflict = await checkContext(context)
      if (conflict) {
        setIssue(conflict)
        await refresh()
        return
      }
      const accepted = await admission.mutateAsync({
        id: goalId,
        data,
        headers: { 'Idempotency-Key': intent.key(data) },
      })
      if (
        !('focus' in accepted.acceptedScope) ||
        !matchesScope({ ...accepted, acceptedScope: accepted.acceptedScope }, data)
      ) {
        setIssue('invalid_scope')
        return
      }
      const next = {
        id: accepted.id,
        base,
        minutes: accepted.acceptedScope.minutes,
        deadline: accepted.deadlineAt,
      }
      remember(storageKey, next)
      setTicket(next)
      intent.clear()
    } catch {
      setIssue('unavailable')
    } finally {
      setRequesting(false)
      submitting.current = false
    }
  }
  function dismiss() {
    remember(storageKey)
    onReview(false)
    setPreview(undefined)
    setTicket(undefined)
    setIssue('')
    admission.reset()
    cancel.reset()
  }
  const code = admission.error?.response?.data.code
  const stale =
    obsolete ||
    ['priority_changed', 'assessment_changed', 'invalid_scope', 'resource_not_found'].includes(
      code ?? issue,
    )
  const [preview, setPreview] = useState<Suggestion>()
  const latestSuggestion = result.data
  const suggestion = preview ?? latestSuggestion
  // Freeze the reviewed version so a background refetch cannot rebind edited fields.
  if (latestSuggestion && !preview) setPreview(latestSuggestion)
  useEffect(() => {
    if (suggestion || receipt) heading.current?.focus()
  }, [suggestion, receipt])
  const saved = receipt?.id ?? latestSuggestion?.savedActionId ?? suggestion?.savedActionId
  const showDraft = !!ticket && !!(suggestion || saved)
  const pending = run?.state === 'pending'
  const expired =
    pending &&
    Date.now() >=
      Math.min(Date.parse(run.deadlineAt), Date.parse(ticket?.deadline ?? run.deadlineAt))
  const failed = run?.state === 'failed' || run?.state === 'canceled'
  const missing = succeeded && result.isSuccess && !latestSuggestion
  const error =
    !!ticket &&
    (status.isError ||
      result.isError ||
      expired ||
      missing ||
      (run && (!('taskKind' in run) || run.taskKind !== 'plan' || run.id !== ticket.id)))
  const blocked = code === 'budget_unavailable' || run?.reason === 'budget_exhausted'
  return (
    <div
      data-priority-step=""
      className="grid min-w-0 items-start gap-4 [overflow-wrap:anywhere] md:grid-cols-[minmax(0,0.85fr)_minmax(0,1.5fr)]"
    >
      <div
        className={
          showDraft
            ? 'relative isolate overflow-hidden rounded-xl bg-foreground p-5 text-background'
            : 'rounded-xl border bg-card p-4'
        }
      >
        {showDraft && !saved && (
          <div className="pointer-events-none absolute right-2 bottom-1 -z-10 w-24 opacity-80">
            <Iteration />
          </div>
        )}
        <p className="font-mono text-xs uppercase">
          {saved ? 'Đã lưu' : showDraft ? `Bản nháp · ${ticket.minutes} phút` : 'Kế hoạch của bạn'}
        </p>
        <h3 tabIndex={-1} ref={heading} className="my-2 text-lg font-bold">
          {title}
        </h3>
        <p className="text-sm">
          <strong>Ưu tiên hiện tại:</strong> {priority.reason}
        </p>
        {showDraft && !saved && (
          <p className="mt-4 min-h-12 pr-24 text-xs">Chỉ bạn có thể lưu bước này.</p>
        )}
      </div>
      {saved ? (
        <div className="panel grid gap-3">
          <h3 role="status">Đã lưu bước gợi ý</h3>
          <strong>{receipt?.task ?? suggestion?.step.task}</strong>
          <Button asChild>
            <a href={`/plan?${new URLSearchParams({ goalId, record: saved })}`}>Mở luyện tập</a>
          </Button>
          <a className="underline" href={`/plan?${new URLSearchParams({ goalId, stepId: saved })}`}>
            Xem kế hoạch đã lưu
          </a>
        </div>
      ) : suggestion && ticket ? (
        <Draft
          goalId={goalId}
          revision={revision}
          initial={{
            selection: { goalId, priority, basePlanRevisionId: ticket.base },
            base: ticket.base,
          }}
          suggestion={suggestion}
          obsolete={
            stale ||
            latestSuggestion?.versionId !== suggestion.versionId ||
            latestSuggestion?.currentness !== 'current' ||
            result.isError ||
            suggestion.currentness !== 'current' ||
            suggestion.step.estimatedMinutes > ticket.minutes
          }
          latest={latest}
          refresh={refresh}
          close={dismiss}
          accepted={(id, task) => {
            setReceipt({ id, task })
            void client.invalidateQueries({ queryKey: getListGoalSuggestionsQueryKey(goalId) })
          }}
        />
      ) : (
        <div className="panel grid min-w-0 gap-3">
          {stale ? (
            <p role="alert">Ưu tiên hoặc nhận định đã thay đổi. Hãy kiểm tra lại khoảng trống.</p>
          ) : issue === 'plan_changed' ? (
            <p role="alert">Kế hoạch đã thay đổi. Xem lại các bước trước khi thử lại.</p>
          ) : error ? (
            <p role="alert">
              {missing
                ? 'Không tìm thấy gợi ý của lần yêu cầu này.'
                : 'Chưa xác nhận được kết quả. Hãy kiểm tra trạng thái.'}
            </p>
          ) : failed ? (
            <p role="alert">
              {blocked
                ? 'Đã hết lượt sử dụng AI.'
                : run.state === 'canceled'
                  ? 'Đã hủy yêu cầu.'
                  : run.reason === 'timed_out'
                    ? 'Đã hết thời gian chờ.'
                    : 'Chưa tạo được bước phù hợp.'}
            </p>
          ) : issue && !requesting ? (
            <p role="alert">
              {blocked
                ? 'Đã hết lượt sử dụng AI. Bạn vẫn có thể tự thêm bước.'
                : 'Tạm thời chưa thể đề xuất bước.'}
            </p>
          ) : (
            <p className="description">
              AI sẽ đề xuất một bước dựa trên ưu tiên này. Bạn có thể chỉnh sửa trước khi thêm vào
              kế hoạch.
            </p>
          )}
          <div className="grid gap-2 lg:grid-cols-2">
            {stale ? (
              <Button
                variant="outline"
                onClick={() => {
                  dismiss()
                  void refresh()
                }}
              >
                Kiểm tra lại ưu tiên
              </Button>
            ) : error ? (
              <Button onClick={() => void (succeeded ? result.refetch() : status.refetch())}>
                Kiểm tra trạng thái
              </Button>
            ) : requesting || (ticket && !failed) ? (
              <SuggestionProgress />
            ) : (
              !blocked && (
                <Button onClick={() => void start()}>
                  {failed || issue ? 'Thử lại' : 'Đề xuất bước tiếp theo'}
                </Button>
              )
            )}
            {pending && run.id === ticket?.id && (
              <Button
                variant="outline"
                disabled={cancel.isPending}
                onClick={() =>
                  cancel.mutate({ id: run.id }, { onSettled: () => void status.refetch() })
                }
              >
                Hủy yêu cầu
              </Button>
            )}
            <Button variant="outline" disabled={requesting} onClick={manual}>
              Tự thêm bước
            </Button>
          </div>
          {cancel.isError && <p role="alert">Chưa xác nhận được yêu cầu hủy.</p>}
          {ticket && (error || failed) && !pending && (
            <Button variant="ghost" onClick={dismiss}>
              Bỏ gợi ý
            </Button>
          )}
        </div>
      )}
    </div>
  )
}

export function SuggestionProgress() {
  const progress = useRef<HTMLParagraphElement>(null)
  useEffect(() => {
    progress.current?.focus({ preventScroll: true })
    progress.current?.scrollIntoView({ block: 'nearest' })
  }, [])
  return (
    <p
      role="status"
      ref={progress}
      tabIndex={-1}
      className="col-span-full flex min-h-10 scroll-my-2 items-center gap-2 rounded-lg bg-muted px-3 py-2 text-sm font-semibold"
    >
      <LoaderCircle aria-hidden size={18} className="shrink-0 motion-safe:animate-spin" />
      AI đang đề xuất bước tiếp theo…
    </p>
  )
}
