import { createFileRoute, Outlet } from '@tanstack/react-router'
import { Workspace } from '@/app/layouts'
export const Route = createFileRoute('/_app')({
  component: () => (
    <Workspace>
      <Outlet />
    </Workspace>
  ),
})
