import { setupWorker } from 'msw/browser'
import { type Config, createDb } from './db/create-db'
import { handlers } from './handlers'

const worker = setupWorker()
let ready: ReturnType<typeof worker.start> | undefined
export async function startMocks(settings: Partial<Config>) {
  worker.resetHandlers(...handlers(createDb(settings)))
  ready ??= worker.start({ quiet: true, onUnhandledFrame: 'bypass' })
  await ready
}
