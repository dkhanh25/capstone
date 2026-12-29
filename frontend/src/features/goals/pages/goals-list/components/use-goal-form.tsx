import { useForm, useStore } from '@tanstack/react-form'
import { type FormEvent, useEffect, useRef, useState } from 'react'
import { z } from 'zod'
import { fieldErrors } from '@/api'
import type { Goal, Problem } from '@/api/generated/uc01-goals'
import { FormTextField } from '@/components/forms'

const schema = z.object({
  title: z.string().trim().min(1, 'Nhập tên mục tiêu.'),
  skillContext: z.string().trim(),
  minutesPerSession: z
    .string()
    .trim()
    .refine(
      (value) =>
        !value ||
        (/^[0-9]+$/.test(value) && Number.isSafeInteger(Number(value)) && Number(value) > 0),
      'Nhập số phút nguyên lớn hơn 0 hoặc để trống.',
    ),
})
const fields = [
  ['title', 'Tên mục tiêu (bắt buộc)'],
  ['skillContext', 'Bối cảnh (không bắt buộc)'],
  ['minutesPerSession', 'Số phút mỗi lần làm việc (không bắt buộc)'],
] as const

export type GoalValues = Pick<Goal, 'title' | 'skillContext' | 'minutesPerSession'>
export function toDraft(goal?: GoalValues) {
  return {
    title: goal?.title ?? '',
    skillContext: goal?.skillContext ?? '',
    minutesPerSession: goal?.minutesPerSession?.toString() ?? '',
  }
}
export function toValues(draft: z.infer<typeof schema>): GoalValues {
  return {
    title: draft.title.trim(),
    skillContext: draft.skillContext.trim() || null,
    minutesPerSession: draft.minutesPerSession.trim() ? Number(draft.minutesPerSession) : null,
  }
}
export function useGoalForm({
  initial,
  problem,
  clearError,
  save,
}: {
  initial?: GoalValues
  problem?: Problem
  clearError: () => void
  save: (values: GoalValues) => Promise<void>
}) {
  const [advanced, show] = useState(false)
  const errors = problem?.status === 422 ? fieldErrors(problem) : {}
  const form = useForm({
    defaultValues: toDraft(initial),
    validators: { onSubmit: schema },
    onSubmit: ({ value }) => save(toValues(value)),
  })
  const element = useRef<HTMLFormElement>(null)
  const pending = useStore(form.store, (state) => state.isSubmitting)
  const attempts = useStore(form.store, (state) => state.submissionAttempts)
  useEffect(() => {
    if (attempts && !pending && (!problem || problem.status === 422)) {
      element.current?.querySelector<HTMLElement>('[aria-invalid=true]')?.focus()
    }
  }, [attempts, pending, problem])

  const formProps = {
    ref: element,
    onSubmit: (event: FormEvent<HTMLFormElement>) => {
      event.preventDefault()
      if (!advanced && form.state.values.title.trim()) {
        show(true)
        return
      }
      if (!form.state.isSubmitting) void form.handleSubmit()
    },
  }
  const inputs = (
    <fieldset disabled={pending} className="grid min-w-0 gap-5">
      {fields
        .filter(([key]) => advanced || key === 'title')
        .map(([name, label]) => (
          <form.Field key={name} name={name}>
            {(field) => (
              <FormTextField
                label={label}
                value={field.state.value}
                onBlur={field.handleBlur}
                onChange={(value) => {
                  clearError()
                  field.handleChange(value)
                }}
                error={field.state.meta.errors[0]?.message ?? errors[name]}
              />
            )}
          </form.Field>
        ))}
    </fieldset>
  )
  return { form, pending, formProps, inputs, advanced, show }
}
