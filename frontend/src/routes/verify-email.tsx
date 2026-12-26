import { createFileRoute } from '@tanstack/react-router'
import { AccessPage } from '@/features/access'
export const Route = createFileRoute('/verify-email')({
  component: () => <AccessPage initial="verify" />,
})
