import { useQuery } from '@tanstack/react-query'
import { Link } from '@tanstack/react-router'
import { addDays, format, isSameDay, startOfWeek } from 'date-fns'
import { ChevronLeft, ChevronRight } from 'lucide-react'
import { useId, useState } from 'react'
import { useGetGoal, useListGoals } from '@/api/generated/uc01-goals'
import {
  type Checkpoint,
  getListCheckpointsQueryKey,
  listCheckpoints,
} from '@/api/generated/uc08a-checkpoints'
import { env } from '@/app/config'
import { nextAction } from '@/features/actions/next-action'
import { usePlan } from '@/features/planning'
import { useLocalDay } from './use-local-day'

const reminders = env.VITE_ENABLE_REMINDERS === 'true'
const weekdays = ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN']

type WeekProps = { goalId?: string; onNavigate?: () => void }

export function ThisWeek({ goalId, onNavigate }: WeekProps) {
  const [today] = useLocalDay()
  const [choice, select] = useState<Date>()
  const selected = choice ?? today
  const isToday = isSameDay(selected, today)
  const monday = startOfWeek(selected, { weekStartsOn: 1 })
  const name = useId()
  const params = { from: monday.toISOString(), to: addDays(monday, 7).toISOString(), limit: 100 }
  const week = useQuery({
    queryKey: [...getListCheckpointsQueryKey(params), 'week'],
    enabled: reminders,
    refetchInterval: 60000,
    queryFn: async ({ signal }) => {
      const items: Checkpoint[] = []
      let cursor: string | undefined
      do {
        const page = await listCheckpoints({ ...params, cursor }, undefined, signal)
        items.push(...page.items)
        if (page.nextCursor && page.nextCursor === cursor)
          throw new Error('Repeated calendar cursor')
        cursor = page.nextCursor ?? undefined
      } while (cursor)
      return items
    },
  })
  const active = useListGoals(
    { state: 'active', limit: 1 },
    { query: { enabled: !goalId && (reminders || isSameDay(selected, today)) } },
  )
  const id = goalId ?? active.data?.items[0]?.id
  const items = reminders && week.isSuccess ? week.data : []
  const reviews = items.filter((item) => isSameDay(item.dueAt, selected))
  const title = isSameDay(monday, startOfWeek(today, { weekStartsOn: 1 }))
    ? 'Tuần này'
    : `${format(monday, 'dd/MM')} – ${format(addDays(monday, 6), 'dd/MM')}`
  return (
    <section aria-label="Tuần này" className="workspace-week">
      <div className="week-header">
        <h2 aria-live="polite">{title}</h2>
        <button type="button" aria-label="Tuần trước" onClick={() => select(addDays(selected, -7))}>
          <ChevronLeft size={14} aria-hidden />
        </button>
        <button type="button" aria-label="Tuần sau" onClick={() => select(addDays(selected, 7))}>
          <ChevronRight size={14} aria-hidden />
        </button>
      </div>
      <div className="week-days" role="radiogroup" aria-label="Ngày trong tuần">
        {weekdays.map((label, index) => {
          const day = addDays(monday, index)
          const scheduled = items.some((item) => isSameDay(item.dueAt, day))
          const current = isSameDay(day, today)
          return (
            <label key={label}>
              <input
                className="sr-only"
                type="radio"
                name={name}
                aria-label={`${label}, ${format(day, 'dd/MM/yyyy')}${scheduled ? ', có lịch rà soát' : ''}`}
                checked={isSameDay(day, selected)}
                onChange={() => select(current ? undefined : day)}
              />
              <time
                dateTime={format(day, 'yyyy-MM-dd')}
                aria-current={current ? 'date' : undefined}
              >
                {label}
                <b>{day.getDate()}</b>
                {scheduled && <i aria-hidden />}
              </time>
            </label>
          )
        })}
      </div>
      <div aria-live="polite" className="week-details">
        {reminders && week.isError ? (
          <button type="button" className="min-h-11 underline" onClick={() => void week.refetch()}>
            Thử tải lại lịch
          </button>
        ) : reminders && week.isPending ? (
          <p>Đang tải lịch…</p>
        ) : reviews.length ? (
          reviews.map((item) => (
            <Review key={item.reminderId} item={item} onNavigate={onNavigate} />
          ))
        ) : isToday && !reminders ? (
          <TodayAction goalId={id} onNavigate={onNavigate} />
        ) : reminders && selected >= today && id ? (
          <Link
            to="/schedule"
            search={{ goalId: id, day: format(selected, 'yyyy-MM-dd') }}
            onClick={onNavigate}
            className="week-action"
          >
            <span>
              <strong className="block">Chưa có lịch</strong>Đặt lịch cho {format(selected, 'd')}{' '}
              thg {format(selected, 'M')}
            </span>
            <ChevronRight size={16} aria-hidden />
          </Link>
        ) : (
          <p>Chưa có lịch ngày {format(selected, 'dd/MM')}.</p>
        )}
      </div>
    </section>
  )
}

function Review({ item, onNavigate }: { item: Checkpoint; onNavigate?: () => void }) {
  const goal = useGetGoal(item.goalId)
  if (goal.isPending) return <p>Đang tải mục tiêu…</p>
  if (goal.isError || goal.data.state !== 'active') return <p>Mục tiêu không khả dụng.</p>
  return (
    <Link to="/plan" onClick={onNavigate} search={{ goalId: item.goalId }} className="week-action">
      <span className="min-w-0">
        <strong className="block truncate" title={goal.data.title}>
          Rà soát {goal.data.title}
        </strong>
        <time dateTime={item.dueAt}>
          {isSameDay(item.dueAt, new Date()) ? 'Hôm nay' : format(item.dueAt, 'dd/MM')} ·{' '}
          {format(item.dueAt, 'HH:mm')}
        </time>
      </span>
      <ChevronRight aria-hidden size={16} />
    </Link>
  )
}

function TodayAction({ goalId: id, onNavigate }: WeekProps) {
  const goal = useGetGoal(id ?? '', { query: { enabled: !!id } })
  const plan = usePlan(id ?? '', goal.data?.state === 'active')
  const action = plan.isSuccess ? nextAction(plan.data.items) : undefined
  return (
    <Link to="/today" onClick={onNavigate} search={{ goalId: id }} className="week-action">
      <span className="min-w-0">
        <strong className="block truncate">{action?.step.task ?? 'Xem việc hôm nay'}</strong>
        <span className="block">Hôm nay</span>
      </span>
      <ChevronRight size={16} aria-hidden />
    </Link>
  )
}
