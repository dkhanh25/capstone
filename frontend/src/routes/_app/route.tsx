import { createFileRoute, Outlet, redirect } from '@tanstack/react-router'
import { sessionKey } from '@/api'
import { Workspace } from '@/app/layouts'
import { destination } from '@/features/access/destination'
export const Route = createFileRoute('/_app')({
  beforeLoad: ({ location }) => {
    if (
      typeof window !== 'undefined' &&
      import.meta.env.MODE !== 'mock' &&
      !localStorage.getItem(sessionKey)
    )
      throw redirect({
        to: '/login',
        search: { next: destination(location.pathname + location.searchStr) },
        replace: true,
      })
  },
  component: () => (
    <Workspace>
      <Outlet />
    </Workspace>
  ),
})
