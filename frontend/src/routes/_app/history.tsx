import { createFileRoute } from '@tanstack/react-router'
import { z } from 'zod'
import { env } from '@/app/config'
import { ReviewPage } from '@/features/reviews'
export const Route = createFileRoute('/_app/history')({
  validateSearch: z.object({
    goalId: z
      .string()
      .regex(/^[a-zA-Z0-9_-]+$/)
      .optional()
      .catch(undefined),
  }),
  component: HistoryRoute,
})
function HistoryRoute() {
  const { goalId } = Route.useSearch()
  return env.VITE_ENABLE_REVIEWS === 'true' ? (
    <ReviewPage key={goalId} goalId={goalId} />
  ) : (
    <a href="/goals">Về mục tiêu</a>
  )
}
