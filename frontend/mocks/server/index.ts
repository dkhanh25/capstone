import { readFileSync } from 'node:fs'
import { createServer, type ServerResponse } from 'node:http'
import { getResponse } from 'msw'
import pino from 'pino'
import { setup } from '../../../contracts/assessment/fixture.json'
import { configSchema } from '../db/create-db'
import { createDemoDb } from '../db/demo'
import { handlers, identify } from '../handlers'

const port = Number(process.env.MOCK_PORT ?? 4000)
const logger = pino(
  process.stdout.isTTY
    ? { transport: { target: 'pino-pretty', options: { singleLine: true } } }
    : {},
)
const clients = new Set<ServerResponse>()
const history: object[] = []
let db = createDemoDb()
const status = () => ({
  settings: db.settings,
  goals: db.goals.length,
  // Count requests made during this session, excluding the saved demo result.
  runs: db.runs.size + db.mappings.size + db.planRuns.size - Number(db.runs.has('demo-assessment')),
  history,
})
function publish() {
  const message = `data: ${JSON.stringify(status())}\n\n`
  for (const client of clients) client.write(message)
}
const server = createServer(async (req, res) => {
  try {
    if (![`localhost:${port}`, `127.0.0.1:${port}`].includes(req.headers.host ?? ''))
      return res.writeHead(403).end()
    const url = new URL(req.url ?? '/', `http://127.0.0.1:${port}`)
    res.setHeader('cache-control', 'no-store')
    if (url.pathname === '/__mock')
      return res
        .writeHead(200, { 'content-type': 'text/html; charset=utf-8' })
        .end(readFileSync(new URL('./dashboard.html', import.meta.url)))
    if (url.pathname === '/__mock/events') {
      res.writeHead(200, { 'content-type': 'text/event-stream', connection: 'keep-alive' })
      clients.add(res)
      res.on('close', () => clients.delete(res))
      publish()
      return
    }
    const chunks: Buffer[] = []
    let length = 0
    for await (const chunk of req) {
      length += chunk.length
      if (length > 1048576) return res.writeHead(413).end()
      chunks.push(chunk)
    }
    const body = Buffer.concat(chunks)
    if (url.pathname.startsWith('/__mock/')) {
      if (req.method === 'GET' && url.pathname === '/__mock/state')
        return res
          .writeHead(200, { 'content-type': 'application/json' })
          .end(JSON.stringify(status()))
      if (req.method !== 'POST' || req.headers['x-mock-control'] !== '1')
        return res.writeHead(403).end()
      if (url.pathname === '/__mock/reset') db = createDemoDb()
      else if (url.pathname === '/__mock/clear') history.length = 0
      else if (url.pathname === '/__mock/config') {
        const config = configSchema.parse({ ...db.settings, ...JSON.parse(body.toString()) })
        if (config.dataset !== db.settings.dataset) db = createDemoDb(config)
        else db.settings = config
      } else if (url.pathname === '/__mock/assess') {
        const result = await fetch(url.origin + setup.post.path, {
          method: 'POST',
          headers: { ...setup.post.headers, 'Idempotency-Key': crypto.randomUUID() },
          body: JSON.stringify(setup.post.body),
        })
        const path = result.headers.get('location')
        if (path) {
          const timer = setInterval(async () => {
            try {
              const response = await fetch(url.origin + path)
              if (!response.ok || (await response.json()).state !== 'pending') clearInterval(timer)
            } catch {
              clearInterval(timer)
            }
          }, 900)
        }
        return res.writeHead(result.status).end()
      } else return res.writeHead(404).end()
      publish()
      return res.writeHead(204).end()
    }
    if (!url.pathname.startsWith('/api/v1/')) return res.writeHead(404).end()
    const request = new Request(url, {
      method: req.method,
      headers: req.headers as Record<string, string>,
      body: body.length ? new Uint8Array(body) : undefined,
    })
    const started = performance.now()
    const { operation, path } = identify(request)
    const { dataset, failure, session, outcome } = db.settings
    const result = await getResponse(handlers(db), request)
    const entry = {
      time: new Date().toISOString(),
      method: req.method,
      path,
      operation: operation ?? 'unhandled',
      status: result?.status ?? 501,
      ms: Math.round(performance.now() - started),
      correlation: result?.headers.get('x-correlation-id'),
      dataset,
      failure,
      session,
      outcome,
    }
    history.unshift(entry)
    if (history.length > 150) history.pop()
    logger[entry.status >= 400 || !entry.status ? 'warn' : 'info'](
      { ...entry, time: undefined },
      'mock',
    )
    publish()
    if (!result) return res.writeHead(501).end()
    if (result.type === 'error') return res.destroy()
    res.writeHead(result.status, Object.fromEntries(result.headers))
    res.end(Buffer.from(await result.arrayBuffer()))
  } catch {
    if (!res.headersSent) res.writeHead(400)
    res.end()
  }
})
server.listen(port, '127.0.0.1', () => logger.info(`Controls: http://127.0.0.1:${port}/__mock`))
