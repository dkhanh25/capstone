import { useQueryClient } from '@tanstack/react-query'
import { useRouterState } from '@tanstack/react-router'
import { ChevronDown, Crosshair, PanelLeft } from 'lucide-react'
import { type ReactNode, useEffect, useState } from 'react'
import { sessionKey } from '@/api'
import { useGetCurrentSession } from '@/api/generated/uc00-accounts'
import { useGetGoal } from '@/api/generated/uc01-goals'
import { env } from '@/app/config'
import { ErrorState, LoadingState } from '@/components/feedback'
import { loginUrl } from '@/features/access'
import { AccountPanel } from '@/features/account'
import { GoalSwitcher } from '@/features/goals'
import { ReminderBell } from '@/features/schedule'
import { useWorkspace } from '@/stores'
import { Brand, BrandMark, MobileNav, Sidebar } from './navigation'
import { WorkspaceSearch } from './workspace-search'

export function Workspace({ children }: { children: ReactNode }) {
  const pathname = useRouterState({ select: (s) => s.location.pathname })
  const goalId = useWorkspace((s) => s.goalId)
  const client = useQueryClient()
  const [collapsed, toggle] = useState(false)
  const [accountOpen, setAccountOpen] = useState(false)
  const openSettings = () => setAccountOpen(true)

  const session = useGetCurrentSession({ query: { refetchOnWindowFocus: false } })
  useEffect(() => {
    function reset(event: Event) {
      client.clear()
      useWorkspace.getState().select()
      if (event instanceof StorageEvent && event.newValue) window.location.reload()
      else window.location.replace(loginUrl(event instanceof CustomEvent && event.detail?.expired))
    }
    function sync(event: StorageEvent) {
      if (!event.key || event.key === sessionKey) reset(event)
    }
    window.addEventListener('storage', sync)
    window.addEventListener('eterate:logout', reset)
    return () => {
      window.removeEventListener('storage', sync)
      window.removeEventListener('eterate:logout', reset)
    }
  }, [client])
  useEffect(() => {
    if (session.error?.response?.status === 401) window.location.replace(loginUrl(true))
  }, [session.error])
  if (session.isPending) return <LoadingState />
  if (session.isError)
    return (
      <ErrorState
        expired={session.error.response?.status === 401}
        retry={() => void session.refetch()}
      />
    )
  return (
    <div className="workspace flex min-h-screen">
      {!collapsed && <Sidebar pathname={pathname} goalId={goalId} onSettings={openSettings} />}
      <div className="min-w-0 flex-1">
        <header>
          <button
            type="button"
            className="sidebar-toggle hidden md:grid"
            aria-label="Bật tắt thanh bên"
            aria-expanded={!collapsed}
            onClick={() => toggle(!collapsed)}
          >
            <PanelLeft size={18} />
          </button>
          {(pathname === '/evidence' ||
            pathname === '/assessments' ||
            pathname === '/goals' ||
            pathname === '/plan' ||
            pathname === '/today') &&
          goalId ? (
            <GoalHeader path={pathname} id={goalId} />
          ) : (
            <div className="md:hidden">
              <Brand />
            </div>
          )}
          <div className="ml-auto flex shrink-0 items-center md:gap-2">
            <WorkspaceSearch />
            {env.VITE_ENABLE_REMINDERS === 'true' && <ReminderBell goalId={goalId} />}
            <AccountPanel session={session.data} open={accountOpen} onOpenChange={setAccountOpen} />
          </div>
        </header>
        <main key={pathname} className="workspace-content">
          {children}
        </main>
        <MobileNav pathname={pathname} goalId={goalId} onSettings={openSettings} />
      </div>
    </div>
  )
}

function GoalHeader({
  id,
  path,
}: {
  id: string
  path: '/evidence' | '/assessments' | '/goals' | '/today' | '/plan'
}) {
  const goal = useGetGoal(id, { query: { structuralSharing: false, refetchOnMount: false } })
  return (
    <div className="mr-auto flex min-w-0 items-center gap-2 pr-2 md:ml-3 md:border-l md:pl-4">
      <span className="brand md:hidden">
        <BrandMark />
      </span>
      <Crosshair size={17} className="hidden shrink-0 md:block" />
      <GoalSwitcher path={path} goalId={id} label={goal.data?.title ?? 'Đổi mục tiêu'} />
      <ChevronDown size={16} className="shrink-0" aria-hidden />
    </div>
  )
}
