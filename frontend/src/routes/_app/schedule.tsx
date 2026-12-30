import { createFileRoute } from '@tanstack/react-router'
import { z } from 'zod'
import { env } from '@/app/config'
import { goalSearch } from '@/features/goals'
import { SchedulePage } from '@/features/schedule'
export const Route = createFileRoute('/_app/schedule')({
  validateSearch: goalSearch
    .pick({ goalId: true })
    .extend({ day: z.iso.date().optional().catch(undefined) }),
  component: Schedule,
})
function Schedule() {
  const { goalId, day } = Route.useSearch()
  return env.VITE_ENABLE_REMINDERS === 'true' ? (
    <SchedulePage key={JSON.stringify([goalId, day])} goalId={goalId} day={day} />
  ) : (
    <a href="/goals">Về mục tiêu</a>
  )
}
