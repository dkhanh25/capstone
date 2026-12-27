import { createFileRoute } from '@tanstack/react-router'
import { env } from '@/app/config'
import { goalSearch } from '@/features/goals'
import { SchedulePage } from '@/features/schedule'
export const Route = createFileRoute('/_app/schedule')({
  validateSearch: goalSearch.pick({ goalId: true }),
  component: Schedule,
})
function Schedule() {
  const { goalId } = Route.useSearch()
  return env.VITE_ENABLE_REMINDERS === 'true' ? (
    <SchedulePage key={goalId} goalId={goalId} />
  ) : (
    <a href="/goals">Về mục tiêu</a>
  )
}
