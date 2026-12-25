import { z } from 'zod'
import type { Goal, GoalCriterion, GoalState } from '../../src/api/generated/uc01-goals'
import type { DB } from '../db/create-db'
import { logEvent } from './events'
import { json, problem } from './responses'

export const goalInput = z.strictObject({
  title: z.string().trim().min(1),
  skillContext: z.string().trim().min(1).nullable(),
  minutesPerSession: z.number().int().positive().nullable(),
  criteria: z.array(
    z.strictObject({
      criterionVersionId: z.string().regex(/^[A-Za-z0-9_-]+$/),
      role: z.enum(['target', 'exploration']),
    }),
  ),
})
const transitions: Record<GoalState, Record<string, GoalState>> = {
  active: { pause: 'paused', close: 'closed' },
  paused: { resume: 'active', close: 'closed' },
  closed: { reopen: 'active' },
}
function withAvailability(db: DB, goal: Goal): Goal {
  return {
    ...goal,
    criteria: goal.criteria.map((pin) =>
      db.retired.has(pin.criterionVersionId) ? { ...pin, selectable: false } : pin,
    ),
  }
}
function targetIds(goal: Goal) {
  return goal.criteria
    .filter((c) => c.role === 'target')
    .map((c) => c.criterionVersionId)
    .sort()
    .join(',')
}
export function goals(db: DB, req: Request, id: string | undefined, body: unknown) {
  const { searchParams, pathName } = {
    searchParams: new URL(req.url).searchParams,
    pathName: new URL(req.url).pathname,
  }
  const item = db.goals.find((row) => row.goal.id === id)
  if (id && !item) return problem(404)
  if (req.method === 'GET' && !id) {
    const state = searchParams.get('state')
    const offset = Number(searchParams.get('cursor') ?? 0)
    const limit = Number(searchParams.get('limit') ?? 20)
    if (
      (state && !['active', 'closed', 'paused'].includes(state)) ||
      !Number.isSafeInteger(offset) ||
      offset < 0 ||
      !Number.isInteger(limit) ||
      limit < 1 ||
      limit > 100
    )
      return problem(400)
    const rows = db.goals.filter((row) => !state || row.goal.state === state)
    const items = rows
      .slice(offset, offset + limit)
      .map(
        ({
          goal: { id, revisionId, title, state, minutesPerSession, updatedAt },
          evidenceCount,
        }) => ({ id, revisionId, title, state, minutesPerSession, updatedAt, evidenceCount }),
      )
    return json({ items, nextCursor: offset + limit < rows.length ? String(offset + limit) : null })
  }
  const now = new Date().toISOString()
  if (item) {
    const etag = `"${id}-${item.version}"`
    if (req.method === 'GET') return json(withAvailability(db, item.goal), 200, { ETag: etag })
    const match = req.headers.get('if-match')
    if (!match || !/^"[A-Za-z0-9._:-]+"$/.test(match)) return problem(400)
    if (match !== etag) return problem(412)
    if (req.headers.get('content-type')?.split(';')[0]?.trim().toLowerCase() !== 'application/json')
      return problem(415, 'unsupported_media_type')
  }
  if (item && pathName.endsWith('/transitions')) {
    const event = z
      .strictObject({ event: z.enum(['pause', 'resume', 'close', 'reopen']) })
      .safeParse(body)
    if (!event.success) return problem(400)
    const state = transitions[item.goal.state][event.data.event]
    if (!state) return problem(409, 'invalid_transition')
    item.goal = { ...item.goal, state, updatedAt: now }
  } else {
    const parsed = (item ? goalInput.partial() : goalInput).safeParse(body)
    if (!parsed.success || !Object.keys(parsed.data).length)
      return problem(
        422,
        'invalid_goal',
        parsed.success ? 'title' : String(parsed.error.issues[0]?.path[0] ?? 'title'),
      )
    const values = parsed.data
    const criteria: GoalCriterion[] = values.criteria ? [] : (item?.goal.criteria ?? [])
    for (const { criterionVersionId, role } of values.criteria ?? []) {
      const pinned = item?.goal.criteria.find((c) => c.criterionVersionId === criterionVersionId)
      const shared = db.published.find((c) => c.criterionVersionId === criterionVersionId)
      const personal = db.personal.find((c) => c.versionId === criterionVersionId)
      if (!pinned && db.retired.has(criterionVersionId)) return problem(409, 'criterion_retired')

      const pin: GoalCriterion | undefined = pinned
        ? { ...pinned, role }
        : shared
          ? {
              criterionId: shared.criterionId,
              criterionVersionId,
              role,
              scope: 'shared',
              title: shared.content.title,
              versionLabel: shared.versionLabel,
              selectable: true,
            }
          : personal
            ? {
                criterionId: personal.id,
                criterionVersionId,
                role,
                scope: 'personal',
                title: personal.title,
                versionLabel: String(personal.versionNo),
                selectable: true,
              }
            : undefined
      if (!pin) return problem(404)
      if (criteria.some((c) => c.criterionId === pin.criterionId && c.scope === pin.scope))
        return problem(422, 'invalid_goal', 'criteria')
      criteria.push(pin)
    }
    const next = ++db.next
    const goal = {
      ...(item?.goal ?? { createdAt: now, state: 'active' }),
      ...values,
      criteria,
      id: id ?? `g${next}`,
      revisionId: `gr${next}`,
      revisionNo: (item?.goal.revisionNo ?? 0) + 1,
      updatedAt: now,
    } as Goal
    if (!item) {
      db.goals.unshift({ goal, version: 1, evidenceCount: 0 })
      return json(goal, 201, { ETag: `"${goal.id}-1"`, Location: `/api/v1/goals/${goal.id}` })
    }
    db.previousRevisions.set(item.goal.revisionId, item.goal)
    if (goal.skillContext !== item.goal.skillContext || targetIds(goal) !== targetIds(item.goal))
      for (const run of db.runs.values())
        if (run.goalId === id && run.outcome === 'partial') run.outcome = 'historical'
    item.goal = goal
  }
  logEvent(db, item.goal.id, 'goal_change', item.goal.id, 'Cập nhật mục tiêu')
  item.version++
  db.goals = [item, ...db.goals.filter((row) => row !== item)]
  return json(withAvailability(db, item.goal), 200, { ETag: `"${id}-${item.version}"` })
}
