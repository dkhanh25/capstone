import { QueryClientProvider } from '@tanstack/react-query'
import { render } from '@testing-library/react'
import type { ReactNode } from 'react'
import { createQueryClient } from '@/lib/query'
export function renderWithProviders(view: ReactNode) {
  const client = createQueryClient()
  client.setDefaultOptions({ queries: { retry: false, gcTime: 0 } })
  return render(<QueryClientProvider client={client}>{view}</QueryClientProvider>)
}
