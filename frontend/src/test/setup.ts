import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterAll, afterEach, beforeAll } from 'vitest'
import { useWorkspace } from '@/stores'
import { createDb } from '../../mocks/db/create-db'
import { db, server } from '../../mocks/node'

beforeAll(() => server.listen({ onUnhandledFrame: 'error' }))
afterEach(() => {
  cleanup()
  server.resetHandlers()
  Object.assign(db, createDb())
  useWorkspace.getState().select()
  localStorage.clear()
})
afterAll(() => server.close())
