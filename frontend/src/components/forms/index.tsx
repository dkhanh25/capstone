import { useId } from 'react'
import { Input, Label } from '@/components/ui'

type Props = {
  label: string
  value: string
  onChange: (value: string) => void
  onBlur?: () => void
  error?: string
}
function Field({ label, value, onChange, onBlur, error, options }: Props & { options?: string[] }) {
  const id = useId()
  const props = {
    id,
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
      ) : (
        <Input {...props} onChange={(e) => onChange(e.target.value)} />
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
