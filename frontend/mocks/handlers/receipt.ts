import type { DB } from '../db/create-db'
import { problem } from './responses'
export function receipt(
  db: DB,
  req: Request,
  name: string,
  id: string,
  body: unknown,
  write: () => Response,
) {
  const key = req.headers.get('idempotency-key')
  if (!key || !/^[a-zA-Z0-9._:-]{1,128}$/.test(key)) return problem(400)
  if (req.headers.get('content-type')?.split(';')[0]?.trim().toLowerCase() !== 'application/json')
    return problem(415, 'unsupported_media_type')
  const hash = JSON.stringify([id, body])
  const prior = db.receipts.get(`${name}:${key}`)
  if (prior) return prior.hash === hash ? prior.response.clone() : problem(409)
  const response = write()
  if (response.ok) db.receipts.set(`${name}:${key}`, { hash, response: response.clone() })
  return response
}
