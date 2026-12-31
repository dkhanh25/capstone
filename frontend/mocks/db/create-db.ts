import { z } from 'zod'
import { scenarios } from '../../../contracts/assessment/fixture.json'
import { scenarios as goals, setup } from '../../../contracts/uc01-goals/fixture.json'
import {
  scenarios as evidenceCases,
  setup as evidenceSeed,
} from '../../../contracts/uc02-evidence/fixture.json'
import { scenarios as catalog } from '../../../contracts/uc07-catalog/fixture.json'
import { scenarios as privateCriteria } from '../../../contracts/uc11-personal-criteria/fixture.json'
import type { Goal } from '../../src/api/generated/uc01-goals'
import type { EvidenceRevision, SourceKind } from '../../src/api/generated/uc02-evidence'
import type { PublishedCriterion } from '../../src/api/generated/uc07-catalog'
import type { PersonalCriterionVersion } from '../../src/api/generated/uc11-personal-criteria'
export const configSchema = z.object({
  role: z.enum(['learner', 'operator']).default('learner'),
  dataset: z.enum(['normal', 'empty', 'large']),
  session: z.enum(['owner', 'other', 'expired']),
  delay: z.number().int().min(0).max(12000),
  failure: z.enum([
    'none',
    'offline',
    '401',
    '403',
    '404',
    '409',
    '412',
    '422',
    '429',
    '500',
    '503',
  ]),
  outcome: z.enum([
    'partial',
    'insufficient',
    'invalidOutput',
    'timeout',
    'historical',
    'canceled',
    'pending',
  ]),
})
export type Config = z.infer<typeof configSchema>
export const defaults: Config = {
  role: 'learner',
  dataset: 'normal',
  session: 'owner',
  delay: 0,
  failure: 'none',
  outcome: 'partial',
}
export function seed(dataset: Config['dataset']) {
  const names = [
    'Kiểm thử phần mềm',
    'Thiết kế REST API',
    'Tối ưu truy vấn SQL',
    'Đánh giá mã nguồn',
    'Tự động hóa kiểm thử',
  ]
  return Array.from({ length: dataset === 'empty' ? 0 : dataset === 'large' ? 65 : 5 }, (_, i) => {
    const goal = {
      ...setup.goal,
      id: `g${i + 1}`,
      title: names[i] ?? `Mục tiêu ${i + 1}`,
      state: i % 5 === 3 ? 'paused' : i % 5 === 4 ? 'closed' : 'active',
      revisionId: i ? `rev-${i}` : setup.goal.revisionId,
      criteria:
        i === 0
          ? setup.goal.criteria
          : i === 2
            ? goals.updateTargetCriterion.response.body.criteria.filter(
                (c) => c.scope === 'personal',
              )
            : i === 4
              ? goals.readRetiredPin.response.body.criteria.map((pin) => ({
                  ...pin,
                  criterionVersionId: setup.retiredCriterionVersionId,
                  versionLabel: '0.0',
                }))
              : [],
    } as Goal
    return {
      goal: structuredClone(goal),
      version: goal.revisionNo,
      evidenceCount: i ? 0 : setup.evidenceIds.length,
    }
  })
}
export type EvidenceRow = {
  goalId: string
  id: string
  sourceKind: SourceKind
  etag: string
  items: EvidenceRevision[]
  inUse: boolean
}
function seedEvidence(dataset: Config['dataset']): EvidenceRow[] {
  if (dataset === 'empty') return []
  const { id, sourceKind, etag, items } = evidenceCases.revisions.response.body
  return [
    {
      goalId: evidenceSeed.goalId,
      id,
      sourceKind: sourceKind as SourceKind,
      etag,
      items: structuredClone(items),
      inUse: true,
    },
  ]
}
export function createDb(config: Partial<Config> = {}) {
  const settings = { ...defaults, ...config }
  const { criterionId, criterionVersionId, code, versionLabel, content, publishedAt } =
    catalog.publish.response.body
  const published = [
    { criterionId, criterionVersionId, code, versionLabel, content, publishedAt },
    ...catalog.listPublished.response.body.items,
  ] as PublishedCriterion[]
  const personal = structuredClone(
    privateCriteria.listVersions.response.body.items,
  ) as PersonalCriterionVersion[]
  return {
    settings,
    feedback: new Map<string, import('../../src/api/generated/uc05-progress').Feedback>(),
    versions: new Map<
      string,
      { value: import('../../src/api/generated/uc07-catalog').CatalogVersion; ETag: string }
    >(),
    exports: new Map<string, import('../../src/api/generated/uc09-exports').ExportStatus>(),
    previews: new Map<
      string,
      { value: import('../../src/api/generated/uc09-deletions').DeletionPreview; stamp: string }
    >(),
    deletions: new Map<string, { receipt: string | null; at: number }>(),
    reminders: new Map<string, import('../../src/api/generated/uc08a-reminders').Reminder>(),
    deliveries: new Map<string, import('../../src/api/generated/uc08a-reminders').Delivery[]>(),
    access: { verified: false, reset: false },
    displayNames: { owner: 'Minh Anh', other: 'An' },
    published,
    retired: new Set([setup.retiredCriterionVersionId]),
    personal,
    archivedPersonal: new Map<string, string>(),
    goals: seed(settings.dataset),
    evidence: seedEvidence(settings.dataset),
    previousRevisions: new Map<string, Goal>(),
    reviews: [] as import('../../src/api/generated/uc06-reviews').Review[],
    events: new Map<string, import('../../src/api/generated/uc06-reviews').HistoryEvent[]>(),
    actionResults: new Map<string, import('../../src/api/generated/uc05-actions').ActionResult[]>(),
    paused: new Map<
      string,
      { state: import('../../src/api/generated/uc05-actions').ActionState; reason: string | null }
    >(),
    planRuns: new Map<string, import('../handlers/suggestions').PlanRun>(),
    plans: new Map<string, import('../handlers/planning').Plan>(),
    disputes: new Map<string, import('../../src/api/generated/uc03-dispute').DisputeRecorded>(),
    mappings: new Map<string, import('../handlers/mapping').MappingJob>(),
    runs: new Map<
      string,
      {
        created: number
        deadlineAt: string
        outcome: Config['outcome']
        goalId: string
        evidenceRevisionIds?: string[]
        cancelRequested?: boolean
        snapshot?: import('../../src/api/generated/uc03-assessments').Assessment
      }
    >(),
    receipts: new Map<string, { hash: string; response: Response }>(),
    next: 100,
  }
}
export type DB = ReturnType<typeof createDb>
export function runStatus(db: DB, id: string) {
  const run = db.runs.get(id)
  if (!run) return
  const { created, deadlineAt, outcome } = run
  if (
    ((outcome !== 'canceled' || !run.cancelRequested) && Date.now() - created < 1800) ||
    (outcome === 'pending' && Date.now() < Date.parse(deadlineAt))
  )
    return { id, state: 'pending', reason: null, deadlineAt, resultRefs: [] }
  const final = {
    ...scenarios[outcome === 'pending' ? 'timeout' : outcome].http.final.body,
    id,
    deadlineAt,
  }
  if (run.snapshot)
    return {
      ...final,
      resultRefs: final.resultRefs.map((r) => ({
        ...r,
        assessmentId: run.snapshot?.assessmentId ?? r.assessmentId,
      })),
    }
  return final
}
