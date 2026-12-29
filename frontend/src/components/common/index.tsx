import { Target } from 'lucide-react'
import type { ReactNode } from 'react'
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
  AlertDialogTrigger,
} from '@/components/ui/alert-dialog'
import { Breadcrumb } from './breadcrumb'
export function PageHeader({
  title,
  children,
  parent,
}: {
  title: string
  children?: ReactNode
  parent?: ReactNode
}) {
  return (
    <>
      {parent && <Breadcrumb parent={parent} current={title} />}
      <div className="flex flex-wrap items-center justify-between gap-3 mb-5">
        <h1>{title}</h1>
        {children}
      </div>
    </>
  )
}
export function EmptyState({ children }: { children: ReactNode }) {
  return (
    <div className="panel flex items-center gap-3">
      <Target aria-hidden className="shrink-0" />
      {children}
    </div>
  )
}
type Fact = [label: string, value: ReactNode]
export function Facts({ items }: { items: Fact[] }) {
  return (
    <dl className="facts">
      {items
        .filter(([, value]) => value !== null && value !== undefined && value !== '')
        .map(([label, value]) => (
          <div key={label}>
            <dt>{label}</dt>
            <dd>{value}</dd>
          </div>
        ))}
    </dl>
  )
}
export type Tone = 'good' | 'warn' | 'active' | 'neutral'
export function Status({ tone = 'neutral', children }: { tone?: Tone; children: ReactNode }) {
  return (
    <span className="status" data-tone={tone}>
      {children}
    </span>
  )
}
export function ConfirmDialog({
  title,
  description,
  trigger,
  action = 'Xác nhận',
  confirm,
}: {
  title: string
  description: string
  trigger: ReactNode
  action?: string
  confirm: () => void
}) {
  return (
    <AlertDialog>
      <AlertDialogTrigger asChild>{trigger}</AlertDialogTrigger>
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>{title}</AlertDialogTitle>
          <AlertDialogDescription>{description}</AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Hủy</AlertDialogCancel>
          <AlertDialogAction onClick={confirm}>{action}</AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  )
}
