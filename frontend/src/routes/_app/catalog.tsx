import { createFileRoute } from '@tanstack/react-router'
import { env } from '@/app/config'
import { OperatorPage } from '@/features/operator'
export const Route = createFileRoute('/_app/catalog')({ component: Catalog })
function Catalog() {
  return env.VITE_ENABLE_OPERATOR === 'true' ? (
    <OperatorPage />
  ) : (
    <a href="/criteria">Về bộ tiêu chí</a>
  )
}
