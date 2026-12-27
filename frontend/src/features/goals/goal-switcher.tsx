import { useState } from 'react'
import { useListGoals } from '@/api/generated/uc01-goals'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetTitle,
  SheetTrigger,
} from '@/components/ui/sheet'

type Props = { goalId: string; path: '/today' | '/plan' | '/evidence' | '/schedule' | '/privacy' }
const states = { active: 'Đang thực hiện', paused: 'Tạm dừng', closed: 'Đã đóng' }
export function GoalSwitcher(props: Props) {
  return (
    <Sheet>
      <SheetTrigger className="min-h-11 shrink-0 font-medium underline underline-offset-4">
        Đổi mục tiêu
      </SheetTrigger>
      <SheetContent
        side="bottom"
        className="mx-auto max-h-[85dvh] max-w-xl overflow-y-auto rounded-t-2xl bg-card p-6 pb-[max(1.5rem,env(safe-area-inset-bottom))]"
      >
        <SheetTitle>Đổi mục tiêu</SheetTitle>
        <SheetDescription>
          Chọn mục tiêu để mở ngay trên trang này. Thay đổi chưa lưu sẽ mất khi chuyển.
        </SheetDescription>
        <Choices {...props} />
      </SheetContent>
    </Sheet>
  )
}
function Choices({ goalId, path }: Props) {
  const [cursor, setCursor] = useState<string>()
  const query = useListGoals({ limit: 5, cursor })
  if (query.isPending) return <LoadingState />
  if (query.isError)
    return (
      <ErrorState
        retry={() => void query.refetch()}
        expired={query.error.response?.status === 401}
      />
    )
  const next = query.data.nextCursor
  return (
    <div className="grid gap-2">
      {query.data.items.map((goal) => {
        const content = (
          <>
            <strong>{goal.title}</strong>
            <span className="block text-xs text-muted-foreground">
              {goalId === goal.id ? 'Đang chọn · ' : ''}
              {states[goal.state]}
            </span>
          </>
        )
        return goalId === goal.id ? (
          <div key={goal.id} className="rounded-lg bg-muted p-3 [overflow-wrap:anywhere]">
            {content}
          </div>
        ) : (
          <a
            key={goal.id}
            className="rounded-lg p-3 [overflow-wrap:anywhere] hover:bg-muted"
            href={`${path}?goalId=${encodeURIComponent(goal.id)}`}
          >
            {content}
          </a>
        )
      })}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <a href="/goals" className="underline">
          Quản lý mục tiêu
        </a>
        {cursor && (
          <Button variant="outline" onClick={() => setCursor(undefined)}>
            Trang đầu
          </Button>
        )}
        {next && <Button onClick={() => setCursor(next)}>Tiếp theo</Button>}
      </div>
    </div>
  )
}
