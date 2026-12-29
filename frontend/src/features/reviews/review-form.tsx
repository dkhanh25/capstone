import { useForm, useStore } from '@tanstack/react-form'
import { useState } from 'react'
import type { Action } from '@/api/generated/uc05-actions'
import { type CreateReview, type Draft, useCreateGoalReview } from '@/api/generated/uc06-reviews'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { SourcePicker } from '@/features/actions'
import { useIntent } from '@/lib/use-intent'

export const observations = {
  not_started: 'Chưa bắt đầu',
  in_progress: 'Đang làm',
  blocked: 'Gặp trở ngại',
  paused: 'Tạm dừng',
  skipped: 'Bỏ qua',
  completed: 'Đã hoàn thành',
}
export const choices = {
  keep_plan: 'Giữ kế hoạch',
  revise_plan: 'Chỉnh kế hoạch',
  clarify: 'Làm rõ thông tin',
  pause: 'Tạm nghỉ',
  reassess: 'Đánh giá lại',
}
type Props = {
  goalId: string
  plan: { items: Action[]; planRevisionId: string | null }
  draft: Draft | null
  refresh: () => Promise<void>
  close: (saved: boolean) => void
}
export function ReviewForm({ goalId, plan, draft, refresh, close }: Props) {
  const [base, setBase] = useState(plan.planRevisionId)
  const mutation = useCreateGoalReview()
  const intent = useIntent()
  const stale = base !== plan.planRevisionId
  const form = useForm({
    defaultValues: {
      actionId: draft?.kind === 'review' ? (draft.actionId ?? '') : '',
      observation: '' as CreateReview['observation'] | '',
      reflection: draft?.kind === 'review' ? draft.text : '',
      obstacles: '',
      evidence: '',
      resultId: '',
      choice: 'keep_plan' as CreateReview['nextChoice'],
      reason: '',
    },
    onSubmit: async ({ value: v }) => {
      if (stale || mismatch || !v.observation || mutation.isPending) return
      const data: CreateReview = {
        expectedPlanRevisionId: base,
        actionId: v.actionId || null,
        observation: v.observation,
        resultIds: v.resultId ? [v.resultId] : [],
        reflection: v.reflection.trim() || null,
        obstacles: v.obstacles.trim() || null,
        evidenceRevisionId: v.evidence || null,
        nextChoice: v.choice,
        nextReason: v.reason.trim() || null,
      }
      try {
        await mutation.mutateAsync({
          id: goalId,
          data,
          headers: { 'Idempotency-Key': intent.key(data) },
        })
        await refresh()
        close(true)
      } catch {
        await refresh()
      }
    },
  })
  const v = useStore(form.store, (s) => s.values)
  const action = plan.items.find((a) => a.id === v.actionId)
  const result = action?.latestResult
  const mismatch = (!!v.actionId && !action) || (!!v.resultId && v.resultId !== result?.id)
  return (
    <form
      className="border-t pt-4"
      onSubmit={(e) => {
        e.preventDefault()
        void form.handleSubmit()
      }}
    >
      <fieldset disabled={mutation.isPending} className="grid max-w-2xl min-w-0 gap-5">
        <legend className="mb-2 text-base font-semibold">Viết tổng kết</legend>
        <p className="text-muted-foreground">
          Ghi nhận tình hình và dự định tiếp theo. Thay đổi trạng thái hoặc đánh giá lại cần thao
          tác riêng.
        </p>
        <label className="grid gap-2 font-medium">
          Phạm vi
          <select
            className="filter w-full"
            value={v.actionId}
            onChange={(e) => {
              form.setFieldValue('actionId', e.target.value)
              form.setFieldValue('resultId', '')
            }}
          >
            <option value="">Toàn bộ mục tiêu</option>
            {plan.items.map((a) => (
              <option key={a.id} value={a.id}>
                {a.step.task}
              </option>
            ))}
          </select>
        </label>
        {result && (
          <label className="flex min-h-9 items-center gap-3">
            <input
              type="checkbox"
              checked={v.resultId === result.id}
              onChange={(e) => form.setFieldValue('resultId', e.target.checked ? result.id : '')}
            />
            Kèm kết quả đã ghi{result.note && `: ${result.note}`}
          </label>
        )}
        <label className="grid gap-2 font-medium">
          Tình hình thực tế
          <select
            required
            className="filter w-full"
            value={v.observation}
            onChange={(e) =>
              form.setFieldValue('observation', e.target.value as CreateReview['observation'])
            }
          >
            <option value="">Chọn tình hình</option>
            {Object.entries(observations).map(([id, name]) => (
              <option key={id} value={id}>
                {name}
              </option>
            ))}
          </select>
        </label>
        <FormTextField
          multiline
          label="Điều đã học (không bắt buộc)"
          value={v.reflection}
          onChange={(s) => form.setFieldValue('reflection', s)}
        />
        <FormTextField
          label="Trở ngại (không bắt buộc)"
          value={v.obstacles}
          onChange={(s) => form.setFieldValue('obstacles', s)}
        />
        <SourcePicker
          goalId={goalId}
          value={v.evidence}
          change={(s) => form.setFieldValue('evidence', s)}
        />
        <label className="grid gap-2 font-medium">
          Dự định tiếp theo
          <select
            className="filter w-full"
            value={v.choice}
            onChange={(e) =>
              form.setFieldValue('choice', e.target.value as CreateReview['nextChoice'])
            }
          >
            {Object.entries(choices).map(([id, name]) => (
              <option key={id} value={id}>
                {name}
              </option>
            ))}
          </select>
        </label>
        <FormTextField
          label="Lý do (không bắt buộc)"
          value={v.reason}
          onChange={(s) => form.setFieldValue('reason', s)}
        />
        {mismatch ? (
          <p role="alert">Bước hoặc kết quả đã thay đổi. Chọn lại phạm vi.</p>
        ) : stale ? (
          <>
            <p role="alert">Kế hoạch đã thay đổi. Xem lại các bước trước khi lưu.</p>
            <ul>
              {plan.items.map((a) => (
                <li key={a.id}>{a.step.task}</li>
              ))}
            </ul>
            <Button
              type="button"
              variant="outline"
              onClick={() => {
                mutation.reset()
                setBase(plan.planRevisionId)
              }}
            >
              Dùng kế hoạch mới
            </Button>
          </>
        ) : (
          mutation.isError && (
            <p role="alert">Chưa lưu được tổng kết. Kiểm tra dữ liệu rồi thử lại.</p>
          )
        )}
        <div className="flex flex-wrap gap-2">
          <Button
            type="submit"
            disabled={mismatch || stale || !v.observation || mutation.isPending}
          >
            Lưu tổng kết
          </Button>
          <Button type="button" variant="outline" onClick={() => close(false)}>
            Hủy
          </Button>
        </div>
      </fieldset>
    </form>
  )
}
