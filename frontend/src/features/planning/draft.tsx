import { useForm, useStore } from '@tanstack/react-form'
import { useState } from 'react'
import { z } from 'zod'
import { type PrioritySelected, useSavePlanStepDraft } from '@/api/generated/uc04'
import { useAppendManualAction } from '@/api/generated/uc05-progress'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { useIntent } from '@/lib/use-intent'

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
  manualRoute?: boolean
  goalId: string
  initial: { selection?: PrioritySelected; base: string | null }
  refresh: () => Promise<void>
  latest: string | null | undefined
  close: (task?: string) => void
}
export function Draft({ manualRoute, goalId, initial, refresh, latest, close }: Props) {
  const intent = useIntent()
  const linked = useSavePlanStepDraft()
  const manual = useAppendManualAction()
  const mutation = manualRoute ? manual : linked
  const [base, setBase] = useState(initial.base)
  const [priority, setPriority] = useState(initial.selection?.priority)
  const [checked, check] = useState(false)
  const form = useForm({
    defaultValues: { task: '', expectedOutput: '', completionCondition: '', minutes: '' },
    onSubmit: async ({ value }) => {
      check(true)
      const parsed = schema.safeParse(value)
      if (!parsed.success) return
      const { minutes, ...rest } = parsed.data
      const data = {
        priorityId: priority?.id ?? null,
        expectedPlanRevisionId: base,
        step: { ...rest, ...(minutes ? { estimatedMinutes: Number(minutes) } : {}) },
      }
      const headers = { 'Idempotency-Key': intent.key(data) }
      try {
        const saved = manualRoute
          ? await manual.mutateAsync({
              id: goalId,
              data: { expectedPlanRevisionId: base, step: data.step },
              headers,
            })
          : await linked.mutateAsync({ id: goalId, data, headers })
        await refresh()
        close(saved.step.task)
      } catch {
        await refresh()
      }
    },
  })
  const values = useStore(form.store, (s) => s.values)
  const errors = checked ? schema.safeParse(values).error?.flatten().fieldErrors : undefined
  const code = mutation.error?.response?.data.code
  const stale =
    code === 'priority_changed' || code === 'assessment_changed' || code === 'resource_not_found'
  const changed = code === 'plan_changed'
  return (
    <form
      className="panel grid min-w-0 gap-4"
      onSubmit={(e) => {
        e.preventDefault()
        void form.handleSubmit()
      }}
    >
      <h3 className="text-base font-semibold">Bước mới</h3>
      <p className="text-muted-foreground">
        {priority
          ? `Cho ưu tiên ${priority.basis.conditionRef}: ${priority.reason}`
          : 'Bước này không gắn với ưu tiên nào.'}
      </p>
      <fieldset disabled={mutation.isPending} className="grid max-w-2xl min-w-0 gap-4">
        {fields.map(([name, label]) => (
          <FormTextField
            key={name}
            label={label}
            value={values[name]}
            onChange={(v) => form.setFieldValue(name, v)}
            error={errors?.[name]?.[0]}
          />
        ))}
        {changed ? (
          <>
            <p role="alert">Kế hoạch đã thay đổi. Xem lại danh sách trên trước khi thêm bước.</p>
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
          </>
        ) : stale ? (
          <>
            <p role="alert">Căn cứ đã thay đổi hoặc không còn khả dụng. Bản nháp vẫn được giữ.</p>
            {priority && (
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
          mutation.isError && <p role="alert">Chưa lưu được bước. Kiểm tra nội dung rồi thử lại.</p>
        )}
        <div className="flex flex-wrap gap-2">
          <Button type="submit" disabled={changed || stale || mutation.isPending}>
            Thêm vào kế hoạch
          </Button>
          <Button type="button" variant="outline" onClick={() => close()}>
            Bỏ bản nháp
          </Button>
        </div>
      </fieldset>
    </form>
  )
}
