import { useQueryClient } from '@tanstack/react-query'
import { useRouterState } from '@tanstack/react-router'
import {
  BookOpen,
  FolderOpen,
  History,
  ListChecks,
  PanelLeft,
  PanelsTopLeft,
  ScanLine,
  Target,
} from 'lucide-react'
import { type ReactNode, useEffect, useState } from 'react'
import { sessionKey } from '@/api'
import { useGetCurrentSession } from '@/api/generated/uc00-accounts'
import { env } from '@/app/config'
import { ErrorState, LoadingState } from '@/components/feedback'
import { useWorkspace } from '@/stores'

const navigation = [
  ['Hôm nay', PanelsTopLeft],
  ['Kế hoạch', ListChecks],
  ['Minh chứng', FolderOpen],
  ['Nhận định', ScanLine],
  ['Lịch sử', History],
  ['Mục tiêu', Target],
  ['Bộ tiêu chí', BookOpen],
] as const
function Brand() {
  return (
    <strong className="brand">
      <i aria-hidden /> {env.VITE_APP_NAME}
    </strong>
  )
}
export function Workspace({ children }: { children: ReactNode }) {
  const pathname = useRouterState({ select: (s) => s.location.pathname })
  const goalId = useWorkspace((s) => s.goalId)
  const client = useQueryClient()
  const [collapsed, toggle] = useState(false)
  const session = useGetCurrentSession({ query: { refetchOnWindowFocus: false } })
  useEffect(() => {
    function reset() {
      client.clear()
      useWorkspace.getState().select()
      window.location.reload()
    }
    function sync(event: StorageEvent) {
      if (!event.key || event.key === sessionKey) reset()
    }
    window.addEventListener('storage', sync)
    window.addEventListener('eterate:logout', reset)
    return () => {
      window.removeEventListener('storage', sync)
      window.removeEventListener('eterate:logout', reset)
    }
  }, [client])
  if (session.isPending) return <LoadingState />
  if (session.isError)
    return (
      <ErrorState
        expired={session.error.response?.status === 401}
        retry={() => void session.refetch()}
      />
    )
  return (
    <div className="flex min-h-screen">
      {!collapsed && (
        <aside className="hidden md:block">
          <Brand />
          <nav aria-label="Không gian">
            {navigation.map(([name, Icon], i) => (
              <div key={name}>
                {(i === 0 || i === 5) && <small>{i === 0 ? 'Không gian' : 'Quản lý'}</small>}
                {i === 5 ||
                i === 2 ||
                i === 1 ||
                (i === 4 && env.VITE_ENABLE_REVIEWS === 'true') ? (
                  <a
                    href={
                      i === 5
                        ? '/goals'
                        : `/${i === 1 ? 'plan' : i === 4 ? 'history' : 'evidence'}${goalId ? `?goalId=${goalId}` : ''}`
                    }
                    aria-current={
                      pathname.startsWith(
                        i === 5 ? '/goals' : i === 1 ? '/plan' : i === 4 ? '/history' : '/evidence',
                      )
                        ? 'page'
                        : undefined
                    }
                  >
                    <Icon />
                    {name}
                  </a>
                ) : (
                  <span aria-disabled="true">
                    <Icon />
                    {name}
                  </span>
                )}
              </div>
            ))}
          </nav>
        </aside>
      )}
      <div className="min-w-0 flex-1">
        <header>
          <button
            type="button"
            className="hidden md:block"
            aria-label="Bật tắt thanh bên"
            onClick={() => toggle(!collapsed)}
          >
            <PanelLeft size={18} />
          </button>
          <div className="md:hidden">
            <Brand />
          </div>
          <div className="flex items-center gap-2">
            <span className="avatar">{session.data.displayName.charAt(0)}</span>
            {session.data.displayName}
          </div>
        </header>
        <main>{children}</main>
      </div>
    </div>
  )
}
