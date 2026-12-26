import { createFileRoute, redirect } from '@tanstack/react-router'
import { sessionKey } from '@/api'
import { Guide } from '@/features/guide'
export const Route = createFileRoute('/')({
  beforeLoad: () => {
    if (typeof window !== 'undefined' && localStorage.getItem(sessionKey))
      throw redirect({ to: '/goals', replace: true })
  },
  component: () => <Guide />,
})
