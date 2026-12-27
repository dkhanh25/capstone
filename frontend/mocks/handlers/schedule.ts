import { tz } from '@date-fns/tz'
import { format, parseISO } from 'date-fns'
import { z } from 'zod'
import { setup } from '../../../contracts/uc08a-reminders/fixture.json'
import type { Reminder } from '../../src/api/generated/uc08a-reminders'
import type { DB } from '../db/create-db'
import { json, problem } from './responses'

const body = z.strictObject({
  state: z.enum(['enabled', 'paused', 'disabled']),
  emailOptIn: z.boolean(),
  timezone: z.string().min(1).nullable(),
  localDueAt: z
    .string()
    .regex(/^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d$/)
    .nullable(),
})
function page(items: unknown[], params: URLSearchParams) {
  const start = Number(params.get('cursor') ?? 0)
  const size = Number(params.get('limit') ?? 20)
  if (!Number.isInteger(start) || start < 0 || !Number.isInteger(size) || size < 1 || size > 100)
    return problem(400)
  return json({
    items: items.slice(start, start + size),
    nextCursor: start + size < items.length ? String(start + size) : null,
  })
}
const headers = (r: Reminder) => ({ ETag: `"${r.id}-${r.scheduleVersion}"` })
export async function schedule(db: DB, req: Request, id: string | undefined, op: string) {
  const params = new URL(req.url).searchParams
  const owner = db.settings.session === 'owner'
  if (op === 'listCheckpoints') {
    const from = Date.parse(params.get('from') ?? ''),
      to = Date.parse(params.get('to') ?? '')
    if (!(from < to)) return problem(400)
    const rows = [...db.reminders.values()]
      .flatMap((r) => {
        if (
          !owner ||
          !r.dueAt ||
          r.state !== 'enabled' ||
          !db.goals.some((g) => g.goal.id === r.goalId && g.goal.state === 'active')
        )
          return []
        const due = Date.parse(r.dueAt)
        if (
          due < from ||
          due >= to ||
          db.reviews.some((v) => v.goalId === r.goalId && Date.parse(v.createdAt) >= due)
        )
          return []
        return [
          {
            reminderId: r.id,
            goalId: r.goalId,
            scheduleVersion: r.scheduleVersion,
            dueAt: r.dueAt,
            timezone: r.timezone,
            state: due <= Date.now() ? 'due' : 'upcoming',
          },
        ]
      })
      .sort((a, b) => a.dueAt.localeCompare(b.dueAt) || a.reminderId.localeCompare(b.reminderId))
    return page(rows, params)
  }
  if (!id || !owner) return problem(404)
  if (op === 'listReminderDeliveries') {
    const rem = [...db.reminders.values()].find((r) => r.id === id)
    return rem && db.goals.some((g) => g.goal.id === rem.goalId)
      ? page(db.deliveries.get(id) ?? [], params)
      : problem(404)
  }
  const goal = db.goals.find((g) => g.goal.id === id)?.goal
  if (!goal) return problem(404)
  const current: Reminder = db.reminders.get(id) ?? {
    id: id === setup.goalId ? setup.reminder.id : `rem-${id}`,
    goalId: id,
    scheduleVersion: 0,
    state: 'disabled',
    emailOptIn: false,
    timezone: null,
    dueAt: null,
    localDueAt: null,
  }
  if (op === 'getReminder') {
    db.reminders.set(id, current)
    return json(current, 200, headers(current))
  }
  if (!req.headers.has('if-match')) return problem(400)
  if (req.headers.get('if-match') !== headers(current).ETag) return problem(412)
  const parsed = body.safeParse(await req.json().catch(() => null))
  if (!parsed.success) return problem(422, 'invalid_schedule', 'localDueAt')
  const { localDueAt, timezone, state, emailOptIn } = parsed.data
  let dueAt: string | null = null
  if (localDueAt && timezone) {
    try {
      new Intl.DateTimeFormat('en', { timeZone: timezone })
      const date = parseISO(localDueAt, { in: tz(timezone) })
      if (!Number.isFinite(+date) || format(date, "yyyy-MM-dd'T'HH:mm:ss") !== localDueAt)
        return problem(422, 'invalid_schedule', 'localDueAt')
      dueAt = new Date(+date).toISOString()
    } catch {
      return problem(422, 'invalid_schedule', 'timezone')
    }
  }
  if (state === 'enabled' && (!dueAt || Date.parse(dueAt) <= Date.now() || goal.state !== 'active'))
    return problem(422, 'invalid_schedule', 'localDueAt')
  const next = { ...current, ...parsed.data, dueAt, scheduleVersion: current.scheduleVersion + 1 }
  const previous = db.deliveries.get(current.id) ?? []
  const now = new Date().toISOString()
  for (const row of previous)
    if (row.state === 'pending') {
      row.state = 'suppressed'
      row.updatedAt = now
    }
  if (state === 'enabled' && emailOptIn && dueAt)
    previous.unshift({
      id: `d${++db.next}`,
      scheduleVersion: next.scheduleVersion,
      dueAt,
      updatedAt: now,
      state: 'pending',
      channel: 'email',
    })
  db.deliveries.set(current.id, previous)
  db.reminders.set(id, next)
  return json(next, 200, headers(next))
}
