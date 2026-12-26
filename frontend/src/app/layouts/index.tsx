import { useQueryClient } from '@tanstack/react-query'
import { useRouterState } from '@tanstack/react-router'
import {
  BookOpen,
  FolderOpen,
  History,
  ListChecks,
  LogOut,
  PanelLeft,
  PanelsTopLeft,
  ScanLine,
  Target,
} from 'lucide-react'
import { type ReactNode, useEffect, useState } from 'react'
import { toast } from 'sonner'
import { clearSession, sessionKey } from '@/api'
import { useEndCurrentSession, useGetCurrentSession } from '@/api/generated/uc00-accounts'
import { env } from '@/app/config'
import { ErrorState, LoadingState } from '@/components/feedback'
import { loginUrl } from '@/features/access'
import { useWorkspace } from '@/stores'

const navigation = [
  ['Hôm nay', PanelsTopLeft],
  ['Kế hoạch', ListChecks, '/plan'],
  ['Minh chứng', FolderOpen, '/evidence'],
  ['Nhận định', ScanLine],
  ['Lịch sử', History, env.VITE_ENABLE_REVIEWS === 'true' ? '/history' : undefined],
  ['Mục tiêu', Target, '/goals'],
  ['Bộ tiêu chí', BookOpen, '/criteria'],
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
  const logout = useEndCurrentSession()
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
    <div className="flex min-h-screen">
      {!collapsed && (
        <aside className="hidden md:block">
          <Brand />
          <nav aria-label="Không gian">
            {navigation.map(([name, Icon, path], i) => (
              <div key={name}>
                {(i === 0 || i === 5) && <small>{i === 0 ? 'Không gian' : 'Quản lý'}</small>}
                {path ? (
                  <a
                    href={path + (goalId && path !== '/goals' ? `?goalId=${goalId}` : '')}
                    aria-current={pathname === path ? 'page' : undefined}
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
          <div className="flex min-w-0 items-center gap-2">
            <span className="avatar shrink-0">{session.data.displayName.charAt(0)}</span>
            <span className="hidden truncate sm:inline">{session.data.displayName}</span>
            <button
              type="button"
              className="grid size-11 shrink-0 place-items-center rounded-md hover:bg-muted"
              aria-label="Đăng xuất"
              title="Đăng xuất"
              disabled={logout.isPending}
              onClick={() => {
                const token = localStorage.getItem(sessionKey)
                logout.mutate(undefined, {
                  onSuccess: () => {
                    if (localStorage.getItem(sessionKey) === token) clearSession()
                  },
                  onError: (error) => {
                    if (error.response?.status !== 401)
                      toast.error('Chưa thể đăng xuất. Vui lòng thử lại.')
                  },
                })
              }}
            >
              <LogOut size={19} />
            </button>
          </div>
        </header>
        <main>{children}</main>
      </div>
    </div>
  )
}
