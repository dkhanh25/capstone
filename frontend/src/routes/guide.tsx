import { createFileRoute } from '@tanstack/react-router'
import { sessionKey } from '@/api'
import { Guide } from '@/features/guide'
export const Route = createFileRoute('/guide')({
  component: () => (
    <Guide signedIn={typeof window !== 'undefined' && !!localStorage.getItem(sessionKey)} />
  ),
})
