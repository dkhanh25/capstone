import { createFileRoute, useRouterState } from '@tanstack/react-router'
import { z } from 'zod'
import { AccessPage } from '@/features/access'
export const Route = createFileRoute('/login')({
  validateSearch: z.object({
    next: z.string().optional().catch(undefined),
    expired: z.literal('yes').optional().catch(undefined),
  }),
  component: Login,
})
function Login() {
  const { next, expired } = Route.useSearch()
  const entry = useRouterState({ select: (s) => s.location.state })
  const state = z
    .object({
      accessScreen: z.enum(['login', 'forgot', 'resend']).optional(),
      accessMessage: z.string().optional(),
    })
    .parse(entry)
  return (
    <AccessPage
      initial={state.accessScreen ?? 'login'}
      message={state.accessMessage}
      next={next}
      expired={!!expired}
    />
  )
}
