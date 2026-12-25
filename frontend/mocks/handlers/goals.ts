import { z } from 'zod'
import { setup } from '../../../contracts/uc01-goals/fixture.json'
import type { Goal, GoalState } from '../../src/api/generated/uc01-goals'
import type { DB } from '../db/create-db'
import { json, problem } from './responses'

export const goalInput = z.strictObject({
  title: z.string().trim().min(1),
  skillContext: z.string().trim().min(1).nullable(),
  minutesPerSession: z.number().int().positive().nullable(),
  criteria: z.array(
    z.object({ criterionVersionId: z.string(), role: z.enum(['target', 'exploration']) }),
  ),
})
const transitions: Record<GoalState, Record<string, GoalState>> = {
  active: { pause: 'paused', close: 'closed' },
  paused: { resume: 'active', close: 'closed' },
  closed: { reopen: 'active' },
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
    if (req.method === 'GET') return json(item.goal, 200, { ETag: etag })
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
    if (values.criteria?.some((c) => c.criterionVersionId === setup.retiredCriterionVersionId))
      return problem(409, 'criterion_retired')
    if (
      values.criteria &&
      new Set(values.criteria.map((c) => c.criterionVersionId)).size !== values.criteria.length
    )
      return problem(422, 'invalid_goal', 'criteria')
    const criteria =
      values.criteria?.map((c) => ({
        ...setup.goal.criteria[0],
        ...c,
        scope: c.criterionVersionId === setup.personalCriterionVersionId ? 'personal' : 'shared',
      })) ??
      item?.goal.criteria ??
      []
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
  item.version++
  db.goals = [item, ...db.goals.filter((row) => row !== item)]
  return json(item.goal, 200, { ETag: `"${id}-${item.version}"` })
}
