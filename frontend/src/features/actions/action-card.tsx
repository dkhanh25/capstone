import { useForm, useStore } from '@tanstack/react-form'
import { Link } from '@tanstack/react-router'
import { isAxiosError } from 'axios'
import { ArrowRight, Check, Pencil } from 'lucide-react'
import { useRef, useState } from 'react'
import { z } from 'zod'
import {
  type Action,
  type ActionState,
  type TransitionAction,
  type UpdateAction,
  useTransitionAction,
  useUpdateAction,
} from '@/api/generated/uc05-actions'
import { useRecordActionResult } from '@/api/generated/uc05-progress'
import { env } from '@/app/config'
import { Facts, Status, type Tone } from '@/components/common'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { useRevisionNames } from '@/features/evidence/revision-names'
import { useIntent } from '@/lib/use-intent'
import { DurationButton } from './duration/duration-button'
import { SourcePicker } from './source-picker'

export const states: Record<ActionState, string> = {
  planned: 'Đã lên kế hoạch',
  in_progress: 'Đang làm',
  paused: 'Tạm dừng',
  blocked: 'Gặp trở ngại',
  skipped: 'Đã bỏ qua',
  completed: 'Đã hoàn thành',
}
const tones: Record<ActionState, Tone> = {
  planned: 'neutral',
  in_progress: 'active',
  paused: 'neutral',
  blocked: 'warn',
  skipped: 'neutral',
  completed: 'good',
}
type Mode = TransitionAction['event'] | 'edit' | 'result'
const labels: Record<Mode, string> = {
  start: 'Bắt đầu',
  pause: 'Tạm dừng',
  resume: 'Tiếp tục',
  block: 'Ghi trở ngại',
  continue: 'Tiếp tục làm',
  skip: 'Bỏ qua',
  complete: 'Hoàn thành',
  reopen: 'Mở lại',
  edit: 'Sửa bước',
  result: 'Ghi kết quả',
}
const options: Record<ActionState, Mode[]> = {
  planned: ['start', 'result', 'complete', 'pause', 'skip'],
  in_progress: ['result', 'complete', 'block', 'pause'],
  blocked: ['continue', 'result', 'pause'],
  paused: ['resume'],
  skipped: ['reopen'],
  completed: ['reopen'],
}
const main: Partial<Record<ActionState, Mode>> = {
  planned: 'start',
  in_progress: 'complete',
  blocked: 'continue',
  paused: 'resume',
}
const submits: Partial<Record<Mode, string>> = {
  edit: 'Lưu thay đổi',
  result: 'Lưu kết quả',
  block: 'Lưu trở ngại',
}
const immediate = ['start', 'pause', 'resume', 'continue', 'reopen'] as const
type Immediate = (typeof immediate)[number]
const isImmediate = (mode: Mode): mode is Immediate => immediate.some((event) => event === mode)
export function canPractice(action: Action) {
  return env.VITE_ENABLE_ACTION_WRITES === 'true' && options[action.state].includes('result')
}
type Props = {
  number?: number
  goalPaused?: boolean
  readOnly?: boolean
  action: Action
  goalId: string
  refresh: () => Promise<void>
}
export function ActionCard(props: Props) {
  const { action: a } = props
  const [mode, setMode] = useState<Mode>()
  const [message, notify] = useState('')
  const [error, setError] = useState('')
  const transition = useTransitionAction()
  const r = a.latestResult
  async function apply(event: Immediate) {
    try {
      await transition.mutateAsync({ id: a.id, headers: { 'If-Match': a.etag }, data: { event } })
      await props.refresh()
      notify('Đã cập nhật bước.')
    } catch {
      setError('Chưa xác nhận được thay đổi. Kiểm tra trạng thái mới nhất rồi thử lại.')
      await props.refresh()
    }
  }
  const evidenceName = useRevisionNames(
    props.goalId,
    r?.evidenceRevisionId ? [r.evidenceRevisionId] : [],
  )
  const canEdit = env.VITE_ENABLE_ACTION_WRITES === 'true'
  const minutes = a.step.estimatedMinutes
  const recorded = a.state === 'completed' && r?.actionRevisionId === a.revisionId
  const details = (
    <>
      <Facts
        items={[
          ['Kết quả mong đợi', a.step.expectedOutput],
          ['Hoàn thành khi', recorded ? null : a.step.completionCondition],
          [a.state === 'blocked' ? 'Trở ngại' : 'Lý do', a.stateReason],
          [
            'Vì sao cần làm',
            a.sourcePriority &&
              `${a.sourcePriority.reason} (điều kiện ${a.sourcePriority.basis.conditionRef})`,
          ],
        ]}
      />
      {a.sourcePriority && env.VITE_ENABLE_ASSESSMENTS === 'true' && (
        <a
          className="underline"
          href={`/assessments?${new URLSearchParams({ goalId: props.goalId, assessmentId: a.sourcePriority.basis.assessmentId, criterionVersionId: a.sourcePriority.basis.criterionVersionId })}`}
        >
          Xem căn cứ →
        </a>
      )}
    </>
  )
  const controls =
    canEdit &&
    (mode ? (
      <Editor
        {...props}
        mode={mode}
        close={(s) => {
          setMode(undefined)
          notify(s)
        }}
      />
    ) : (
      <div className="flex flex-wrap gap-2">
        {[...options[a.state], 'edit' as const]
          .sort((x, y) => Number(y === main[a.state]) - Number(x === main[a.state]))
          .map((m) =>
            m === 'result' || m === 'complete' ? (
              <Button
                key={m}
                asChild
                variant={m === main[a.state] ? 'default' : 'outline'}
                disabled={transition.isPending}
              >
                <Link to="/plan" search={{ goalId: props.goalId, record: a.id, intent: m }}>
                  {labels[m]}
                  {m === 'result' && <ArrowRight />}
                </Link>
              </Button>
            ) : (
              <Button
                key={m}
                variant={m === main[a.state] ? 'default' : 'outline'}
                disabled={transition.isPending}
                onClick={() => {
                  notify('')
                  setError('')
                  if (isImmediate(m)) void apply(m)
                  else setMode(m)
                }}
              >
                {m === 'edit' && <Pencil />}
                {labels[m]}
              </Button>
            ),
          )}
      </div>
    ))
  return (
    <article
      className={recorded ? 'panel grid min-w-0 gap-5 md:gap-6' : 'panel grid min-w-0 gap-3'}
    >
      {recorded ? (
        <span className="flex w-fit items-center gap-1.5 rounded bg-muted px-2 py-1 text-[13px] font-medium">
          <span aria-hidden className="size-1.5 rounded-full bg-current" />
          Đã ghi kết quả
        </span>
      ) : (
        <div className="flex flex-wrap items-center justify-between gap-2">
          <span className="rounded bg-muted px-2 py-1 text-xs font-medium">
            •{' '}
            {props.goalPaused && a.state !== 'completed'
              ? 'Tạm dừng mục tiêu'
              : `Bước ${props.number ?? a.position}`}
          </span>
          <DurationButton
            action={a}
            disabled={!!mode || transition.isPending || props.goalPaused || props.readOnly}
            refresh={props.refresh}
            onSaved={(s) => {
              setError('')
              notify(s)
            }}
          />
          <Status tone={tones[a.state]}>{states[a.state]}</Status>
        </div>
      )}
      <h2>{a.step.task}</h2>
      {!recorded && <span className="description">Bản {a.revisionNo}</span>}

      {recorded ? <p>{a.step.completionCondition}</p> : details}
      {r && (
        <div
          className={
            r.actionRevisionId === a.revisionId
              ? 'grid gap-1 rounded-lg bg-[#e7eee5] px-4 py-3.5 text-[13.5px] leading-[1.65] tracking-[-0.2px] text-[#3e5d43]'
              : 'rounded-lg bg-muted p-3'
          }
        >
          <strong>Kết quả đã ghi{r.actionRevisionId !== a.revisionId ? ' ở bản cũ' : ''}</strong>
          {r.note && <p className="whitespace-pre-wrap">{r.note}</p>}
          {r.evidenceRevisionId && <p>Kèm {evidenceName(r.evidenceRevisionId)}</p>}
        </div>
      )}
      {message && <p role="status">{message}</p>}
      {error && <p role="alert">{error}</p>}
      {recorded && env.VITE_ENABLE_REVIEWS === 'true' && (
        <a
          className="inline-flex min-h-10 w-fit items-center gap-2 hover:underline"
          href={`/history?goalId=${encodeURIComponent(props.goalId)}`}
        >
          Xem lịch sử <ArrowRight size={16} aria-hidden />
        </a>
      )}
      {recorded ? (
        <details>
          <summary className="cursor-pointer text-[13px] text-muted-foreground hover:underline">
            Chi tiết bước{canEdit ? ' và thao tác' : ''}
          </summary>
          <div className="mt-4 grid gap-3">
            <span className="description">
              Bước {props.number ?? a.position}, bản {a.revisionNo}
              {minutes && `, ${minutes} phút`}
            </span>
            {details}
            {controls}
          </div>
        </details>
      ) : (
        controls
      )}
    </article>
  )
}
const editSchema = z.object({
  task: z.string().trim().min(1),
  expectedOutput: z.string().trim().min(1),
  completionCondition: z.string().trim().min(1),
  minutes: z
    .string()
    .trim()
    .refine((v) => !v || (/^\d+$/.test(v) && Number.isSafeInteger(+v) && +v > 0)),
})
export function Editor({
  action,
  goalId,
  mode: initialMode,
  durationTag,
  practice,
  refresh,
  close,
}: Props & { mode: Mode; practice?: boolean; durationTag?: string; close: (s: string) => void }) {
  const submitMode = useRef(initialMode)
  const mayComplete = options[action.state].includes('complete')
  const mayRecord = options[action.state].includes('result')
  const [snapshot, setBase] = useState(action)
  // A duration-only edit from this page is already confirmed. Keep the typed note and use its new ETag.
  const base = practice && durationTag === action.etag ? action : snapshot
  const [original] = useState(action.step)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const intent = useIntent()
  const update = useUpdateAction()
  const transition = useTransitionAction()
  const record = useRecordActionResult()
  const stale = base.etag !== action.etag
  const saved = base.latestResult?.actionRevisionId === base.revisionId ? base.latestResult : null
  const form = useForm({
    defaultValues: {
      ...original,
      minutes: String(original.estimatedMinutes ?? ''),
      note: '',
      reason: '',
      evidence: '',
      reuse: initialMode === 'complete' && !!saved,
    },
    onSubmit: async ({ value: v }) => {
      if (stale || busy) return
      const mode = submitMode.current
      if (mode !== 'edit' && !options[action.state].includes(mode))
        return setError('Trạng thái bước đã thay đổi.')
      const id = action.id,
        headers = { 'If-Match': base.etag }
      setBusy(true)
      setError('')
      try {
        if (mode === 'edit') {
          const parsed = editSchema.safeParse(v)
          if (!parsed.success || (!v.minutes && original.estimatedMinutes))
            return setError('Điền đủ nội dung và nhập số phút nguyên dương.')
          const data: Partial<Action['step']> = {}
          for (const k of ['task', 'expectedOutput', 'completionCondition'] as const)
            if (parsed.data[k] !== original[k]) data[k] = parsed.data[k]
          if (v.minutes && +v.minutes !== original.estimatedMinutes)
            data.estimatedMinutes = +v.minutes
          if (!Object.keys(data).length) return setError('Chưa có thay đổi.')
          await update.mutateAsync({ id, headers, data: data as UpdateAction })
        } else if (mode === 'result' || mode === 'complete') {
          if (mode === 'complete' && saved && v.reuse)
            await transition.mutateAsync({
              id,
              headers,
              data: { event: 'complete', resultId: saved.id },
            })
          else {
            const note = v.note.trim()
            if (!note && !v.evidence) return setError('Nhập ghi chú hoặc chọn minh chứng.')
            const result = v.evidence
              ? { evidenceRevisionId: v.evidence, ...(note ? { note } : {}) }
              : { note }
            if (mode === 'result')
              await record.mutateAsync({
                id,
                data: result,
                headers: { ...headers, 'Idempotency-Key': intent.key([id, base.etag, result]) },
              })
            else await transition.mutateAsync({ id, headers, data: { event: 'complete', result } })
          }
        } else {
          const reason = v.reason.trim()
          if (mode === 'block' && !reason) return setError('Nhập lý do gặp trở ngại.')
          const data: TransitionAction =
            mode === 'block'
              ? { event: 'block', reason }
              : mode === 'skip'
                ? { event: 'skip', ...(reason ? { reason } : {}) }
                : { event: mode }
          await transition.mutateAsync({ id, headers, data })
        }
        await refresh()
        close(
          mode === 'result' ? 'Đã ghi kết quả. Trạng thái được giữ nguyên.' : 'Đã cập nhật bước.',
        )
      } catch (err) {
        const status = isAxiosError(err) ? err.response?.status : undefined
        if (status === 409 || status === 412 || status === 404 || (!status && mode !== 'result'))
          await refresh()
        setError(
          status === 404
            ? 'Dữ liệu không còn khả dụng.'
            : status === 422
              ? 'Kiểm tra nội dung đã nhập.'
              : 'Chưa xác nhận được thay đổi. Kiểm tra bản mới nhất trước khi thử lại.',
        )
      } finally {
        setBusy(false)
      }
    },
  })
  const v = useStore(form.store, (s) => s.values)
  const mode = initialMode
  return (
    <form
      className={practice ? 'grid min-w-0 gap-4' : 'grid min-w-0 gap-3 border-t pt-3'}
      onSubmit={(e) => {
        e.preventDefault()
        const trigger = (e.nativeEvent as SubmitEvent).submitter
        submitMode.current = mode
        if (practice) {
          const complete = trigger?.getAttribute('value') === 'complete' || v.reuse
          submitMode.current = mayComplete && complete ? 'complete' : 'result'
        }
        void form.handleSubmit()
      }}
    >
      {!practice && <h3 className="font-semibold">{labels[mode]}</h3>}
      <fieldset
        disabled={busy}
        className={
          practice ? 'grid min-w-0 gap-3 md:[&_textarea]:min-h-[156px]' : 'grid min-w-0 gap-3'
        }
      >
        {mode === 'edit' &&
          (
            [
              ['task', 'Việc cần làm'],
              ['expectedOutput', 'Kết quả mong đợi'],
              ['completionCondition', 'Điều kiện hoàn thành'],
              ['minutes', 'Số phút dự kiến'],
            ] as const
          ).map(([k, label]) => (
            <FormTextField
              key={k}
              label={label}
              value={v[k]}
              onChange={(s) => form.setFieldValue(k, s)}
            />
          ))}
        {(mode === 'block' || mode === 'skip') && (
          <FormTextField
            label={mode === 'block' ? 'Lý do gặp trở ngại' : 'Lý do bỏ qua (không bắt buộc)'}
            value={v.reason}
            onChange={(s) => form.setFieldValue('reason', s)}
          />
        )}
        {(mode === 'complete' || (practice && mayComplete)) && saved && (
          <label className="flex min-h-12 cursor-pointer items-center gap-3 rounded-lg border p-3 has-checked:bg-muted">
            <input
              type="checkbox"
              checked={v.reuse}
              onChange={(e) => form.setFieldValue('reuse', e.target.checked)}
            />
            Dùng kết quả đã ghi
          </label>
        )}
        {(mode === 'complete' || mode === 'result') && !v.reuse && (
          <>
            <FormTextField
              label={practice ? 'Kết quả của bạn' : 'Ghi chú kết quả'}
              multiline
              value={v.note}
              onChange={(s) => form.setFieldValue('note', s)}
            />
            <details>
              <summary className="cursor-pointer text-[13px] text-muted-foreground hover:underline">
                {v.evidence ? 'Đã chọn minh chứng' : 'Đính kèm minh chứng (không bắt buộc)'}
              </summary>
              <div className="mt-2 grid min-w-0">
                <SourcePicker
                  goalId={goalId}
                  value={v.evidence}
                  change={(s) => form.setFieldValue('evidence', s)}
                />
              </div>
            </details>
          </>
        )}
        {stale ? (
          <>
            <p role="alert">Bước đã thay đổi. Kiểm tra nội dung hiện tại phía trên.</p>
            {(mode === 'edit' || (practice ? mayRecord : options[action.state].includes(mode))) && (
              <Button
                type="button"
                variant="outline"
                onClick={() => {
                  setBase(action)
                  form.setFieldValue('reuse', false)
                  setError('')
                }}
              >
                Dùng bản mới làm mốc
              </Button>
            )}
          </>
        ) : (
          error && <p role="alert">{error}</p>
        )}
        {practice ? (
          <>
            <p className="text-[13px] leading-relaxed text-muted-foreground">
              Kết quả được ghi vào lịch sử. Nhận định chỉ thay đổi sau khi bạn rà soát minh chứng.
            </p>
            {mayRecord && !v.reuse && (
              <Button
                variant="outline"
                disabled={stale || busy}
                type="submit"
                value="result"
                className="min-h-10"
              >
                Lưu kết quả
              </Button>
            )}
            {mayComplete && (
              <Button
                disabled={stale || busy}
                type="submit"
                value="complete"
                className="min-h-11 bg-linear-to-b from-[#393a35] to-primary shadow-sm hover:from-primary hover:to-black"
              >
                Hoàn thành <Check />
              </Button>
            )}
            <Button variant="ghost" disabled={busy} type="button" onClick={() => close('')}>
              Quay lại kế hoạch <ArrowRight className="rotate-180" />
            </Button>
          </>
        ) : (
          <div className="flex flex-wrap gap-2">
            <Button disabled={stale || busy} type="submit">
              {submits[mode] ?? labels[mode]}
            </Button>
            <Button variant="outline" type="button" onClick={() => close('')}>
              Hủy
            </Button>
          </div>
        )}
      </fieldset>
    </form>
  )
}
