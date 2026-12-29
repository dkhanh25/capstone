import { createFileRoute } from '@tanstack/react-router'
import { z } from 'zod'
import { env } from '@/app/config'
import { AssessmentPage } from '@/features/assessments'

const id = z.string().min(1).optional().catch(undefined)
export const Route = createFileRoute('/_app/assessments')({
  validateSearch: z.object({
    goalId: z
      .string()
      .regex(/^[A-Za-z0-9_-]+$/)
      .optional()
      .catch(undefined),
    assessmentId: id,
    criterionVersionId: id,
  }),
  component: Page,
})
function Page() {
  const search = Route.useSearch()
  return env.VITE_ENABLE_ASSESSMENTS === 'true' ? (
    <AssessmentPage {...search} />
  ) : (
    <a href="/goals">Về mục tiêu</a>
  )
}
