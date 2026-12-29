import { createFileRoute } from '@tanstack/react-router'
import { z } from 'zod'
import { env } from '@/app/config'
import { OperatorPage } from '@/features/operator'
export const Route = createFileRoute('/_app/catalog')({
  component: Catalog,
  validateSearch: z.object({ review: z.boolean().optional().catch(undefined) }),
})
function Catalog() {
  const { review } = Route.useSearch()
  return env.VITE_ENABLE_OPERATOR === 'true' ? (
    <OperatorPage review={review} />
  ) : (
    <a href="/criteria">Về bộ tiêu chí</a>
  )
}
