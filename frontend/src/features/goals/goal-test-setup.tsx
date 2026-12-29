import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http } from 'msw'
import { vi } from 'vitest'
import { getListGoalsQueryOptions } from '@/api/generated/uc01-goals'
import { createQueryClient } from '@/lib/query'
import { renderWithProviders } from '@/test/render'
import { server } from '../../../mocks/node'
import { GoalsPage } from './index'
import { goalParams } from './schemas'

export async function openGoalSheet(create: boolean) {
  const client = createQueryClient()
  // Start the form scenario once the actual mock response is in the cache.
  await client.fetchQuery(getListGoalsQueryOptions(goalParams({})))
  const user = userEvent.setup({ delay: null })
  renderWithProviders(<GoalsPage search={{}} change={vi.fn()} />, client)
  const trigger = create
    ? screen.getByRole('button', { name: 'Thêm mục tiêu' })
    : await screen.findByRole('button', { name: 'Chỉnh mục tiêu' })
  await user.click(trigger)
  await user.click(screen.getByRole('button', { name: 'Chọn tiêu chí' }))
  return user
}

// Keep the request pending until the test has verified the disabled controls.
export function holdGoalWrite(path: string) {
  let release!: () => void
  const pending = new Promise<void>((resolve) => {
    release = resolve
  })
  server.use(
    http.post(
      path,
      async () => {
        await pending
        // Fall through to the regular mock handler.
      },
      { once: true },
    ),
  )
  return release
}
