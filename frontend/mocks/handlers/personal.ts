import { z } from 'zod'
import type { PersonalCriterionVersion } from '../../src/api/generated/uc11-personal-criteria'
import type { DB } from '../db/create-db'
import { receipt } from './receipt'
import { json, problem } from './responses'

const text = z.string().trim().min(1)
const create = z.strictObject({
  title: text,
  conditions: z.array(text).min(1),
  sources: z.array(text),
})
const append = create.extend({ expectedVersionId: z.string().regex(/^[a-zA-Z0-9_-]+$/) })
export async function writePersonal(db: DB, req: Request, id?: string) {
  const body: unknown = await req.json().catch(() => null)
  const parsed = (id ? append : create).safeParse(body)
  if (!parsed.success)
    return problem(422, 'invalid_criterion', String(parsed.error.issues[0]?.path[0] ?? 'title'))
  const data = parsed.data
  const latest = db.personal.find((v) => v.id === id)
  if (id && !latest) return problem(404)
  return receipt(
    db,
    req,
    id ? 'createPersonalCriterionVersion' : 'createPersonalCriterion',
    id ?? '',
    data,
    () => {
      if (latest && (!('expectedVersionId' in data) || data.expectedVersionId !== latest.versionId))
        return problem(409, 'criterion_changed')
      const n = ++db.next
      const version: PersonalCriterionVersion = {
        id: id ?? `pc${n}`,
        versionId: `pcv${n}`,
        versionNo: (latest?.versionNo ?? 0) + 1,
        scope: 'personal',
        title: data.title,
        conditions: data.conditions.map((text, i) => ({ ref: `R${i + 1}`, text })),
        sources: data.sources,
        createdAt: new Date().toISOString(),
      }
      db.personal.unshift(version)
      return json(version, 201)
    },
  )
}
