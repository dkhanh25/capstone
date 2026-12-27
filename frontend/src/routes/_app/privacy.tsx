import { createFileRoute } from '@tanstack/react-router'
import { env } from '@/app/config'
import { goalSearch } from '@/features/goals'
import { PrivacyPage } from '@/features/privacy'
export const Route = createFileRoute('/_app/privacy')({
  validateSearch: goalSearch.pick({ goalId: true }),
  component: Privacy,
})
function Privacy() {
  const { goalId } = Route.useSearch()
  return env.VITE_ENABLE_PRIVACY === 'true' ? (
    <PrivacyPage key={goalId} goalId={goalId} />
  ) : (
    <a href="/goals">Về mục tiêu</a>
  )
}
