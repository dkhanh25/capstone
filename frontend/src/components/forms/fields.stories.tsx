import { useForm } from '@tanstack/react-form'
import { z } from 'zod'
import { Button } from '@/components/ui'
import { FormSelectField, FormTextField } from './index'
export default { title: 'Common/Forms' }
export function GoalForm() {
  const form = useForm({
    defaultValues: { title: '', minutes: '15' },
    validators: {
      onSubmit: z.object({
        title: z.string().trim().min(1, 'Nhập tên mục tiêu'),
        minutes: z.string(),
      }),
    },
  })
  return (
    <form
      className="grid gap-4 max-w-sm"
      onSubmit={(e) => {
        e.preventDefault()
        void form
          .handleSubmit()
          .then(
            () =>
              e.target instanceof HTMLFormElement &&
              e.target.querySelector<HTMLElement>('[aria-invalid=true]')?.focus(),
          )
      }}
    >
      <form.Field name="title">
        {(field) => (
          <FormTextField
            label="Tên mục tiêu"
            value={field.state.value}
            onChange={field.handleChange}
            error={field.state.meta.errors[0]?.message}
          />
        )}
      </form.Field>
      <form.Field name="minutes">
        {(field) => (
          <FormSelectField
            options={['15', '30', '45']}
            label="Số phút"
            value={field.state.value}
            onChange={field.handleChange}
          />
        )}
      </form.Field>
      <Button type="submit">Kiểm tra</Button>
    </form>
  )
}
