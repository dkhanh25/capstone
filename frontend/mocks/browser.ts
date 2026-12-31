import { setupWorker } from 'msw/browser'
import type { Config } from './db/create-db'
import { createDemoDb } from './db/demo'
import { handlers } from './handlers'

const worker = setupWorker()
let ready: ReturnType<typeof worker.start> | undefined
export async function startMocks(settings: Partial<Config>) {
  worker.resetHandlers(...handlers(createDemoDb(settings)))
  ready ??= worker.start({ quiet: true, onUnhandledFrame: 'bypass' })
  await ready
}
