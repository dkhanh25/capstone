import { type QueryClient, QueryClientProvider } from '@tanstack/react-query'
import {
  ClientOnly,
  createRootRouteWithContext,
  HeadContent,
  Outlet,
  Scripts,
} from '@tanstack/react-router'
import { lazy, Suspense } from 'react'
import { Toaster } from 'sonner'
import { env } from '@/app/config'
import { ErrorState, LoadingState } from '@/components/feedback'
import css from '@/styles/app.css?url'

const Devtools = import.meta.env.DEV ? lazy(() => import('@/app/providers/devtools')) : null
export const Route = createRootRouteWithContext<{ queryClient: QueryClient }>()({
  head: () => ({
    meta: [
      { charSet: 'utf-8' },
      { name: 'viewport', content: 'width=device-width, initial-scale=1, viewport-fit=cover' },
      { title: env.VITE_APP_NAME },
    ],
    links: [
      { rel: 'icon', type: 'image/svg+xml', href: '/eterate.svg' },
      { rel: 'stylesheet', href: css },
    ],
  }),
  shellComponent: ({ children }) => (
    <html lang="vi">
      <head>
        <HeadContent />
      </head>
      <body>
        {children}
        <Scripts />
      </body>
    </html>
  ),
  component: Root,
  pendingComponent: LoadingState,
  errorComponent: ({ reset }) => <ErrorState retry={reset} />,
  notFoundComponent: () => (
    <main>
      Không tìm thấy trang. <a href="/goals">Về mục tiêu</a>
    </main>
  ),
})

function Root() {
  const { queryClient } = Route.useRouteContext()
  return (
    <QueryClientProvider client={queryClient}>
      {/* The static shell has no route content, even when a cached chunk resolves immediately. */}
      <ClientOnly>
        <Outlet />
      </ClientOnly>
      <Toaster />
      {Devtools && (
        <ClientOnly>
          <Suspense fallback={null}>
            <Devtools />
          </Suspense>
        </ClientOnly>
      )}
    </QueryClientProvider>
  )
}
