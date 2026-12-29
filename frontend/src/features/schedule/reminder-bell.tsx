import { addDays, startOfDay } from 'date-fns'
import { Bell, CalendarCheck, CalendarDays } from 'lucide-react'
import { Popover } from 'radix-ui'
import { useEffect, useState } from 'react'
import { useGetGoal } from '@/api/generated/uc01-goals'
import { type Checkpoint, useListCheckpoints } from '@/api/generated/uc08a-checkpoints'
import { ErrorState, LoadingState } from '@/components/feedback'

export function ReminderBell({ goalId }: { goalId?: string }) {
  const [open, setOpen] = useState(false)
  const [day, setDay] = useState(() => startOfDay(new Date()))
  useEffect(() => {
    const timer = window.setTimeout(
      () => setDay(startOfDay(new Date())),
      addDays(day, 1).getTime() - Date.now(),
    )
    return () => window.clearTimeout(timer)
  }, [day])
  const list = useListCheckpoints(
    { from: addDays(day, -30).toISOString(), to: addDays(day, 31).toISOString(), limit: 5 },
    { query: { refetchOnWindowFocus: true, refetchInterval: 60000 } },
  )
  const items = list.data?.items ?? []
  const hasItems = !list.isError && items.length > 0
  return (
    <Popover.Root
      open={open}
      onOpenChange={(next) => {
        if (next) setDay(startOfDay(new Date()))
        setOpen(next)
      }}
    >
      <Popover.Trigger
        aria-label={hasItems ? 'Thông báo, có lịch rà soát' : 'Thông báo'}
        className="relative grid size-11 shrink-0 place-items-center rounded-lg hover:bg-muted data-[state=open]:bg-muted"
      >
        <Bell size={19} strokeWidth={1.7} aria-hidden />
        {hasItems && (
          <span
            aria-hidden
            className="absolute top-2.5 right-2.5 size-2 rounded-full bg-[#f04420] ring-2 ring-card"
          />
        )}
      </Popover.Trigger>
      <Popover.Portal>
        <Popover.Content
          aria-label="Nhắc rà soát"
          align="end"
          sideOffset={4}
          collisionPadding={12}
          className="z-50 max-h-[var(--radix-popover-content-available-height)] w-[min(310px,calc(100vw-24px))] overflow-y-auto rounded-xl border bg-card p-3 shadow-xl [overflow-wrap:anywhere]"
        >
          <h2 className="px-2 py-1 text-sm font-semibold">Nhắc rà soát</h2>
          {list.isError ? (
            <ErrorState retry={() => void list.refetch()} />
          ) : !list.data ? (
            <LoadingState />
          ) : hasItems ? (
            items.map((item) => <Reminder key={item.reminderId} item={item} />)
          ) : (
            <p className="px-2 pb-3 text-muted-foreground">
              Chưa có lịch trong 30 ngày qua và 30 ngày tới.
            </p>
          )}
          {list.data?.nextCursor && (
            <a className="block rounded-lg p-2 hover:bg-muted" href="/schedule">
              Xem tất cả lịch rà soát
            </a>
          )}
          <a
            className="flex min-h-11 items-center gap-3 rounded-lg px-2 hover:bg-muted"
            href={goalId ? `/schedule?goalId=${encodeURIComponent(goalId)}` : '/schedule'}
          >
            <CalendarDays size={17} aria-hidden />
            Chỉnh lịch
          </a>
        </Popover.Content>
      </Popover.Portal>
    </Popover.Root>
  )
}
function Reminder({ item }: { item: Checkpoint }) {
  const goal = useGetGoal(item.goalId)
  const date = new Date(item.dueAt)
  const timeZone = item.timezone
  return (
    <div>
      <p className="border-b px-2 pb-4 text-[13px] text-muted-foreground">
        {goal.data?.title ?? (goal.isPending ? 'Đang kiểm tra…' : 'Mục tiêu không khả dụng.')}
      </p>
      {goal.data?.state === 'active' && (
        <a
          href={`/plan?goalId=${encodeURIComponent(item.goalId)}`}
          className="mt-1 flex min-h-16 items-center gap-3 rounded-lg px-2 py-2 hover:bg-muted"
        >
          <CalendarCheck size={17} aria-hidden />
          <span>
            <time dateTime={item.dueAt} className="block font-medium">
              {date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit', timeZone })} ·{' '}
              {date.toLocaleDateString('vi-VN', { day: 'numeric', month: 'long', timeZone })}
            </time>
            Mở kế hoạch
          </span>
        </a>
      )}
    </div>
  )
}
