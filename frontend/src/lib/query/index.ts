import { QueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
export function createQueryClient() {
  return new QueryClient({
    defaultOptions: {
      queries: {
        staleTime: 15000,
        retry: (count, error) =>
          count < 1 &&
          isAxiosError(error) &&
          (!error.response || [429, 502, 503, 504].includes(error.response.status)),
        retryDelay: (_, error) => {
          const header = isAxiosError(error) ? error.response?.headers['retry-after'] : null
          if (!header) return 800
          return Math.max(
            0,
            Number.isFinite(Number(header))
              ? Number(header) * 1000
              : Date.parse(header) - Date.now(),
          )
        },
      },
      mutations: { retry: false },
    },
  })
}
