import { useQueryClient } from '@tanstack/react-query'
import { useRouterState } from '@tanstack/react-router'
import { PanelLeft } from 'lucide-react'
import { type ReactNode, useEffect, useState } from 'react'
import { sessionKey } from '@/api'
import { useGetCurrentSession } from '@/api/generated/uc00-accounts'
import { ErrorState, LoadingState } from '@/components/feedback'
import { loginUrl } from '@/features/access'
import { AccountPanel } from '@/features/account'
import { useWorkspace } from '@/stores'
import { Brand, MobileNav, Sidebar } from './navigation'

export function Workspace({ children }: { children: ReactNode }) {
  const pathname = useRouterState({ select: (s) => s.location.pathname })
  const goalId = useWorkspace((s) => s.goalId)
  const client = useQueryClient()
  const [collapsed, toggle] = useState(false)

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
      {!collapsed && <Sidebar pathname={pathname} goalId={goalId} />}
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
          <div className="md:hidden">
            <Brand />
          </div>
          <AccountPanel session={session.data} />
        </header>
        <main key={pathname} className="workspace-content">
          {children}
        </main>
        <MobileNav pathname={pathname} goalId={goalId} />
      </div>
    </div>
  )
}
