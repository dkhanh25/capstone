import { createFileRoute } from '@tanstack/react-router'
import { AccessPage } from '@/features/access'
export const Route = createFileRoute('/reset-password')({
  component: () => <AccessPage initial="reset" />,
})
