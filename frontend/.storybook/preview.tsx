import type { Preview } from '@storybook/react-vite'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import {
  createMemoryHistory,
  createRootRoute,
  createRouter,
  RouterContextProvider,
} from '@tanstack/react-router'
import { useState } from 'react'
import { startMocks } from '../mocks/browser'
import { useWorkspace } from '../src/stores'
import '../src/styles/app.css'

function StoryProvider({ children }: { children: React.ReactNode }) {
  const [client] = useState(
    () => new QueryClient({ defaultOptions: { queries: { retry: false } } }),
  )
  const [router] = useState(() =>
    createRouter({ routeTree: createRootRoute(), history: createMemoryHistory() }),
  )
  return (
    <QueryClientProvider client={client}>
      <RouterContextProvider router={router}>{children}</RouterContextProvider>
    </QueryClientProvider>
  )
}
export default {
  loaders: [
    async (context) => {
      useWorkspace.getState().select()
      await startMocks(context.parameters.mock ?? {})
      return {}
    },
  ],
  decorators: [
    (Story, context) => (
      <StoryProvider key={context.id}>
        <Story />
      </StoryProvider>
    ),
  ],
} satisfies Preview
