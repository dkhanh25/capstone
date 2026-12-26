import { useId } from 'react'
import { Input, Label } from '@/components/ui'

type Props = {
  label: string
  value: string
  onChange: (value: string) => void
  onBlur?: () => void
  error?: string
  multiline?: boolean
  type?: 'text' | 'date' | 'email' | 'password'
  name?: string
  autoComplete?: string
}
function Field({
  label,
  value,
  onChange,
  onBlur,
  error,
  options,
  multiline,
  type,
  name,
  autoComplete,
}: Props & { options?: string[] }) {
  const id = useId()
  const props = {
    id,
    name,
    autoComplete,
    value,
    onBlur,
    'aria-invalid': Boolean(error),
    'aria-describedby': error ? `${id}-error` : undefined,
  }
  return (
    <div className="grid gap-2">
      <Label htmlFor={id}>{label}</Label>
      {options ? (
        <select
          {...props}
          className="rounded-md border p-2"
          onChange={(e) => onChange(e.target.value)}
        >
          {options.map((item) => (
            <option key={item}>{item}</option>
          ))}
        </select>
      ) : multiline ? (
        <textarea
          {...props}
          rows={6}
          className="w-full rounded-md border border-input p-3 text-sm leading-relaxed"
          onChange={(e) => onChange(e.target.value)}
        />
      ) : (
        <Input type={type} {...props} onChange={(e) => onChange(e.target.value)} />
      )}
      {error && (
        <p id={`${id}-error`} className="text-destructive" role="alert">
          {error}
        </p>
      )}
    </div>
  )
}
export function FormTextField(props: Props) {
  return <Field {...props} />
}
export function FormSelectField(props: Props & { options: string[] }) {
  return <Field {...props} />
}
