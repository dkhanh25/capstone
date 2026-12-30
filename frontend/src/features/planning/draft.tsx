import { useForm, useStore } from '@tanstack/react-form'
import { X } from 'lucide-react'
import { Dialog } from 'radix-ui'
import { useState } from 'react'
import { z } from 'zod'
import { type PrioritySelected, useSavePlanStepDraft } from '@/api/generated/uc04'
import type { Suggestion } from '@/api/generated/uc05-progress'
import { useAppendManualAction } from '@/api/generated/uc05-progress'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { useIntent } from '@/lib/use-intent'
import { checkContext, findSuggestion } from './suggestion'

const fields = [
  ['task', 'Việc cần làm'],
  ['expectedOutput', 'Kết quả mong đợi'],
  ['completionCondition', 'Điều kiện hoàn thành'],
  ['minutes', 'Số phút dự kiến (không bắt buộc)'],
] as const
const text = z.string().trim().min(1, 'Nhập nội dung.')
const schema = z.object({
  task: text,
  expectedOutput: text,
  completionCondition: text,
  minutes: z
    .string()
    .trim()
    .refine(
      (v) => !v || (/^\d+$/.test(v) && Number(v) > 0 && Number.isSafeInteger(Number(v))),
      'Nhập số phút nguyên dương.',
    ),
})
type Props = {
  suggestion?: Suggestion
  revision?: string
  accepted?: (id: string, task: string) => void
  obsolete?: boolean
  manualRoute?: boolean
  goalId: string
  initial: { selection?: PrioritySelected; base: string | null }
  refresh: () => Promise<void>
  latest: string | null | undefined
  close: (task?: string) => void
}
export function Draft({
  manualRoute,
  goalId,
  initial,
  refresh,
  latest,
  close,
  suggestion,
  revision,
  accepted,
  obsolete,
}: Props) {
  const intent = useIntent()
  const linked = useSavePlanStepDraft()
  const manual = useAppendManualAction()
  const mutation = manualRoute ? manual : linked
  const [base, setBase] = useState(initial.base)
  const [priority, setPriority] = useState(initial.selection?.priority)
  const [checked, check] = useState(false)
  const [editing, edit] = useState(!suggestion)
  const [conflict, setConflict] = useState('')
  const [checking, setChecking] = useState(false)
  const original = suggestion
    ? {
        task: suggestion.step.task,
        expectedOutput: suggestion.step.expectedOutput,
        completionCondition: suggestion.step.completionCondition,
        minutes: String(suggestion.step.estimatedMinutes),
      }
    : { task: '', expectedOutput: '', completionCondition: '', minutes: '' }
  const form = useForm({
    defaultValues: original,
    onSubmit: async ({ value }) => {
      if (changed || stale || busy) return
      check(true)
      const parsed = schema.safeParse(value)
      if (!parsed.success) return
      const { minutes, ...rest } = parsed.data
      const data = {
        priorityId: priority?.id ?? null,
        ...(suggestion ? { suggestionVersionId: suggestion.versionId } : {}),
        expectedPlanRevisionId: base,
        step: { ...rest, ...(minutes ? { estimatedMinutes: Number(minutes) } : {}) },
      }
      const headers = { 'Idempotency-Key': intent.key(data) }
      try {
        if (suggestion && priority && revision) {
          setChecking(true)
          const [issue, current] = await Promise.all([
            checkContext({ goalId, priority, revision, base }),
            findSuggestion(goalId, priority, suggestion.runId),
          ])
          if (current?.savedActionId && current.versionId === suggestion.versionId) {
            accepted?.(current.savedActionId, current.step.task)
            await refresh()
            return
          }
          if (
            issue ||
            current?.currentness !== 'current' ||
            current.versionId !== suggestion.versionId
          ) {
            setConflict(issue ?? 'suggestion_changed')
            await refresh()
            return
          }
        }
        const saved = manualRoute
          ? await manual.mutateAsync({
              id: goalId,
              data: { expectedPlanRevisionId: base, step: data.step },
              headers,
            })
          : await linked.mutateAsync({ id: goalId, data, headers })
        await refresh()
        if (suggestion && 'actionId' in saved) accepted?.(saved.actionId, saved.step.task)
        else close(saved.step.task)
      } catch {
        if (suggestion && priority) {
          // A lost acknowledgement can mean the revision already advanced. Read the
          // receipt before turning the refreshed plan into a conflict.
          const current = await findSuggestion(goalId, priority, suggestion.runId).catch(
            () => undefined,
          )
          if (current?.savedActionId && current.versionId === suggestion.versionId) {
            accepted?.(current.savedActionId, current.step.task)
          } else {
            setConflict('retry')
          }
        }
        await refresh()
      } finally {
        setChecking(false)
      }
    },
  })
  const values = useStore(form.store, (s) => s.values)
  const errors = checked ? schema.safeParse(values).error?.flatten().fieldErrors : undefined
  const busy = mutation.isPending || checking
  const code = mutation.error?.response?.data.code ?? conflict
  const stale =
    obsolete ||
    code === 'suggestion_changed' ||
    (suggestion && code === 'invalid_plan_step') ||
    code === 'priority_changed' ||
    code === 'assessment_changed' ||
    code === 'resource_not_found'
  const changed = code === 'plan_changed' || (!!suggestion && latest !== base)
  const locked = busy || !!(suggestion && (changed || stale))
  const uncertain =
    !!suggestion &&
    mutation.isError &&
    (!mutation.error.response || mutation.error.response.status >= 500)
  const editor = (
    <form
      className={manualRoute ? 'grid min-w-0 gap-4' : 'panel grid min-w-0 gap-4'}
      onSubmit={(e) => {
        e.preventDefault()
        void form.handleSubmit()
      }}
    >
      {suggestion ? (
        <>
          <div className="rounded-lg border bg-background p-3">
            <h3 className="text-sm font-semibold">
              {suggestion.kind === 'clarify' ? 'Làm rõ minh chứng' : 'Luyện tập'} ·{' '}
              {suggestion.step.estimatedMinutes} phút
            </h3>
            {!editing && (
              <>
                <strong>Việc cần làm</strong>
                <p>{values.task}</p>
                <Button
                  type="button"
                  className="px-0"
                  variant="link"
                  disabled={locked || uncertain}
                  onClick={() => edit(true)}
                >
                  Chỉnh bước
                </Button>
              </>
            )}
          </div>
          {!editing && (
            <div className="grid gap-1">
              <strong>Kết quả mong đợi</strong>
              <p>{values.expectedOutput}</p>
              <strong>Khi nào xong?</strong>
              <p>{values.completionCondition}</p>
            </div>
          )}
          <div className="grid gap-1">
            <strong>Vì sao nên làm bước này?</strong>
            <p>{suggestion.reason}</p>
            {suggestion.sources.length ? (
              suggestion.sources.map((source) => (
                <p key={source.url + source.locator}>
                  {/^https?:\/\//i.test(source.url) ? (
                    <a href={source.url} target="_blank" rel="noreferrer" className="underline">
                      {source.title}
                    </a>
                  ) : (
                    source.title
                  )}{' '}
                  · {source.locator}
                </p>
              ))
            ) : (
              <p className="description">Chưa có tài liệu tham khảo phù hợp.</p>
            )}
          </div>
        </>
      ) : (
        !manualRoute && (
          <>
            <h3 className="text-base font-semibold">Bước mới</h3>
            <p className="text-muted-foreground">
              {priority
                ? `Ưu tiên ${priority.basis.conditionRef} · ${priority.reason}`
                : 'Bước thủ công, không gắn ưu tiên.'}
            </p>
          </>
        )
      )}
      {suggestion && (
        <p className="description">Chỉ khi thêm, bước này mới được lưu vào cuối kế hoạch.</p>
      )}
      <fieldset disabled={busy} className="grid min-w-0 gap-4">
        <fieldset className="contents" disabled={uncertain}>
          {editing &&
            fields.map(([name, label]) => (
              <FormTextField
                key={name}
                multiline={
                  suggestion ? name !== 'minutes' : manualRoute && name === 'expectedOutput'
                }
                label={label}
                value={values[name]}
                onChange={(v) => form.setFieldValue(name, v)}
                error={errors?.[name]?.[0]}
              />
            ))}
        </fieldset>
        {editing && suggestion && (
          <Button
            type="button"
            variant="link"
            className="justify-self-start"
            disabled={uncertain}
            onClick={() => {
              form.reset()
              edit(false)
              check(false)
            }}
          >
            Hoàn tác
          </Button>
        )}
        {changed ? (
          <>
            <p role="alert">Kế hoạch đã thay đổi. Xem lại danh sách trên trước khi thêm bước.</p>
            {!suggestion && (
              <Button
                variant="outline"
                type="button"
                disabled={latest === undefined || latest === base}
                onClick={() => {
                  if (latest !== undefined) {
                    setBase(latest)
                    mutation.reset()
                  }
                }}
              >
                Dùng phiên bản mới
              </Button>
            )}
          </>
        ) : stale ? (
          <>
            <p role="alert">Căn cứ đã thay đổi hoặc không còn khả dụng. Bản nháp vẫn được giữ.</p>
            {priority && !suggestion && (
              <Button
                type="button"
                variant="outline"
                onClick={() => {
                  setPriority(undefined)
                  mutation.reset()
                }}
              >
                Tiếp tục thủ công
              </Button>
            )}
          </>
        ) : (
          (mutation.isError || conflict === 'retry') && (
            <p role="alert">Chưa lưu được bước. Kiểm tra nội dung rồi thử lại.</p>
          )
        )}
        {suggestion && !values.minutes && <p role="alert">Nhập số phút dự kiến cho bước gợi ý.</p>}
        <div className={manualRoute ? 'flex flex-row-reverse gap-2 pt-2' : 'flex flex-wrap gap-2'}>
          <Button
            type="submit"
            disabled={changed || stale || busy || (!!suggestion && !values.minutes)}
          >
            {manualRoute ? 'Lưu bước' : 'Thêm vào kế hoạch'}
          </Button>
          <Button type="button" variant="outline" onClick={() => close()}>
            {suggestion ? 'Bỏ gợi ý' : manualRoute ? 'Hủy' : 'Bỏ bản nháp'}
          </Button>
        </div>
      </fieldset>
    </form>
  )
  if (!manualRoute) return editor
  return (
    <Dialog.Root
      open
      onOpenChange={(open) => {
        if (!open && !mutation.isPending) close()
      }}
    >
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 z-50 bg-black/30 backdrop-blur-sm" />
        <Dialog.Content
          onOpenAutoFocus={(event) => {
            const input =
              event.currentTarget instanceof HTMLElement
                ? event.currentTarget.querySelector('input')
                : null
            if (input) {
              event.preventDefault()
              input.focus()
            }
          }}
          aria-describedby={undefined}
          onInteractOutside={(e) => e.preventDefault()}
          className="fixed top-1/2 left-1/2 z-50 grid max-h-[90dvh] w-[calc(100%-28px)] max-w-lg -translate-1/2 gap-5 overflow-auto rounded-[14px] bg-card p-[19px] shadow-xl md:p-6"
        >
          <div className="flex items-center justify-between border-b pb-4">
            <Dialog.Title className="text-[22px]">Thêm bước</Dialog.Title>
            <Dialog.Close
              disabled={mutation.isPending}
              aria-label="Đóng"
              className="-mr-2 grid size-10 place-items-center"
            >
              <X size={18} />
            </Dialog.Close>
          </div>
          {editor}
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}
