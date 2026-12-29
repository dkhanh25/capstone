import { useState } from 'react'
import { useListGoals } from '@/api/generated/uc01-goals'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { ModalBody, ModalContent } from '@/components/ui/modal'
import { Sheet, SheetTrigger } from '@/components/ui/sheet'

type Props = {
  goalId: string
  label?: string
  path:
    | '/goals'
    | '/assessments'
    | '/today'
    | '/plan'
    | '/evidence'
    | '/schedule'
    | '/privacy'
    | '/history'
}
const states = { active: 'Đang thực hiện', paused: 'Tạm dừng', closed: 'Đã đóng' }
export function GoalSwitcher(props: Props) {
  return (
    <Sheet>
      <SheetTrigger
        aria-label={props.label ? `Đổi mục tiêu · ${props.label}` : undefined}
        className={
          props.label
            ? 'min-h-11 max-w-full shrink-0 truncate font-medium underline underline-offset-4'
            : 'min-h-11 shrink-0 font-medium underline underline-offset-4'
        }
      >
        {props.label ?? (props.goalId ? 'Đổi mục tiêu' : 'Chọn một mục tiêu')}
      </SheetTrigger>
      <ModalContent
        phone="bottom"
        title={props.goalId ? 'Đổi mục tiêu' : 'Chọn một mục tiêu'}
        description="Thay đổi chưa lưu trên trang này sẽ mất khi chuyển."
      >
        <ModalBody>
          <Choices {...props} />
        </ModalBody>
      </ModalContent>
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
              {states[goal.state]}
              {goalId === goal.id ? ', đang xem' : ''}
            </span>
          </>
        )
        return goalId === goal.id ? (
          <div
            key={goal.id}
            className="rounded-lg border border-transparent bg-muted p-3 [overflow-wrap:anywhere]"
          >
            {content}
          </div>
        ) : (
          <a
            key={goal.id}
            className="rounded-lg border p-3 [overflow-wrap:anywhere] hover:bg-muted"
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
