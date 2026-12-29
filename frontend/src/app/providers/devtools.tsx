import { TanStackDevtools } from '@tanstack/react-devtools'
import { formDevtoolsPlugin } from '@tanstack/react-form-devtools'
import { ReactQueryDevtoolsPanel } from '@tanstack/react-query-devtools'
import { TanStackRouterDevtoolsPanel } from '@tanstack/react-router-devtools'
import { useSyncExternalStore } from 'react'

const small = typeof window === 'undefined' ? undefined : window.matchMedia('(max-width: 767px)')
function subscribe(change: () => void) {
  small?.addEventListener('change', change)
  return () => small?.removeEventListener('change', change)
}
export default function Devtools() {
  const mobile = useSyncExternalStore(
    subscribe,
    () => small?.matches ?? false,
    () => false,
  )
  return (
    <TanStackDevtools
      key={mobile ? 'mobile' : 'desktop'}
      config={{ triggerHidden: mobile }}
      plugins={[
        { name: 'Query', render: <ReactQueryDevtoolsPanel /> },
        { name: 'Router', render: <TanStackRouterDevtoolsPanel /> },
        formDevtoolsPlugin(),
      ]}
    />
  )
}
