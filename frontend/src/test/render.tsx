import { QueryClientProvider } from '@tanstack/react-query'
import {
  createMemoryHistory,
  createRootRoute,
  createRouter,
  RouterContextProvider,
} from '@tanstack/react-router'
import { render } from '@testing-library/react'
import type { ReactNode } from 'react'
import { createQueryClient } from '@/lib/query'
export function renderWithProviders(view: ReactNode) {
  const client = createQueryClient()
  client.setDefaultOptions({ queries: { retry: false, gcTime: 0 } })
  const router = createRouter({ routeTree: createRootRoute(), history: createMemoryHistory() })
  return render(
    <QueryClientProvider client={client}>
      <RouterContextProvider router={router}>{view}</RouterContextProvider>
    </QueryClientProvider>,
  )
}
