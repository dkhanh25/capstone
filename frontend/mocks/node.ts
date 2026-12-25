import { setupServer } from 'msw/node'
import { createDb } from './db/create-db'
import { handlers } from './handlers'
export const db = createDb()
export const server = setupServer(...handlers(db))
