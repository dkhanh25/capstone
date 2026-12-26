import { createFileRoute } from '@tanstack/react-router'
import { goalSearch } from '@/features/goals'
import { TodayPage } from '@/features/today'

export const Route = createFileRoute('/_app/today')({
  validateSearch: goalSearch.pick({ goalId: true }),
  component: TodayRoute,
})

function TodayRoute() {
  const { goalId } = Route.useSearch()
  return <TodayPage key={goalId} goalId={goalId} />
}
