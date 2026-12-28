import { scenarios } from '../../../contracts/uc03-assessments/fixture.json'
import type { AcceptedScope } from '../../src/api/generated/assessment'
import type { Goal } from '../../src/api/generated/uc01-goals'
import type {
  Assessment,
  ConditionResult,
  CriterionResult,
} from '../../src/api/generated/uc03-assessments'
import { type DB, runStatus } from '../db/create-db'
import { json, problem } from './responses'

export function accessible(db: DB, goalId: string, ids: string[]) {
  return (
    db.goals.some((g) => g.goal.id === goalId) &&
    ids.every((id) =>
      db.evidence.some((e) => e.goalId === goalId && e.items.some((r) => r.revisionId === id)),
    )
  )
}
function matching(db: DB, goal: Goal, scope: AcceptedScope) {
  return [...db.mappings.values()]
    .filter(
      (m) =>
        m.goalId === goal.id &&
        m.scope.goalRevisionId === goal.revisionId &&
        m.outcome !== 'historical' &&
        m.scope.evidenceRevisionIds.every((id) => scope.evidenceRevisionIds.includes(id)) &&
        m.scope.criterionVersionIds.every((id) => scope.criterionVersionIds.includes(id)),
    )
    .flatMap((m) => m.proposals)
}
export function applicable(db: DB, goal: Goal, scope: AcceptedScope) {
  const proposals = matching(db, goal, scope)
  return (
    scope.criterionVersionIds.every((id) =>
      goal.criteria.some((c) => c.criterionVersionId === id && c.role === 'target'),
    ) &&
    scope.mappingDecisionIds.every(
      (id) =>
        (id === 'md1' &&
          goal.id === 'g1' &&
          goal.revisionId === 'gr3' &&
          scope.evidenceRevisionIds.includes('er8') &&
          scope.criterionVersionIds.includes('cv1')) ||
        proposals.some((p) => p.latestDecision?.decisionId === id),
    )
  )
}
export function snapshot(db: DB, goal: Goal, scope: AcceptedScope, runId: string): Assessment {
  const seed = scenarios.partial.response.body.items[0]
  if (!seed) throw Error('Missing assessment fixture')
  const assessmentId = `as${db.runs.size + 1}`
  const proposals = matching(db, goal, scope)
  const source = db.evidence
    .find((e) => e.goalId === goal.id && e.items.some((r) => r.revisionId === 'er8'))
    ?.items.find((r) => r.revisionId === 'er8')
  const criteria = scope.criterionVersionIds.map((criterionVersionId): CriterionResult => {
    const pins =
      db.published.find((p) => p.criterionVersionId === criterionVersionId)?.content.conditions ??
      db.personal.find((p) => p.versionId === criterionVersionId)?.conditions ??
      []
    const conditions = pins.map(({ ref: conditionRef }): ConditionResult => {
      const link = seed.criteria
        .find((c) => c.criterionVersionId === criterionVersionId)
        ?.conditions.find((c) => c.conditionRef === conditionRef)?.citations[0]
      const proposal = proposals.findLast(
        (p) =>
          p.original.conditionRef === conditionRef &&
          p.original.criterionVersionId === criterionVersionId,
      )
      const decision = proposal?.latestDecision
      const reviewed =
        decision && scope.mappingDecisionIds.includes(decision.decisionId)
          ? decision.decisionId
          : scope.mappingDecisionIds.includes('md1')
            ? 'md1'
            : null
      // UC02's er8 is shorter than the independent UC03 example. Never invent the second segment.
      if (
        db.settings.outcome !== 'insufficient' &&
        link &&
        source &&
        scope.evidenceRevisionIds.includes(source.revisionId) &&
        Array.from(source.text).slice(link.start, link.end).join('') === link.excerpt &&
        (!decision || (decision.choice === 'confirm' && reviewed))
      ) {
        return {
          conditionRef,
          finding: 'supported',
          gapId: null,
          reason: 'Đầu vào 0 nằm ngoài phạm vi được chấp nhận.',
          citations: [
            {
              ...link,
              mappingStatus: reviewed ? 'reviewed' : proposal ? 'provisional' : 'direct',
              mappingDecisionId: reviewed,
            },
          ],
        }
      }
      return {
        conditionRef,
        finding: 'missing',
        reason: 'Chưa có đoạn trích phù hợp trong phạm vi đã chọn.',
        citations: [],
        gapId: ['gap', assessmentId, criterionVersionId, conditionRef].join('-'),
      }
    })
    const count = conditions.filter((c) => c.finding === 'supported').length
    return {
      criterionVersionId,
      conditions,
      currentness: 'current',
      support: !count ? 'insufficient' : count === conditions.length ? 'supported' : 'partial',
      explanation: `Có minh chứng cho ${count}/${conditions.length} điều kiện.`,
      limitation: 'Chỉ xét các phiên bản đã chọn.',
      unresolvedQuestion:
        count === conditions.length
          ? null
          : 'Bạn có thể bổ sung minh chứng nào cho các điều kiện còn thiếu?',
    }
  })
  return {
    ...scope,
    assessmentId,
    runId,
    createdAt: new Date().toISOString(),
    methodVersion: seed.methodVersion,
    modelOrigin: seed.modelOrigin,
    criteria,
  }
}
export function results(db: DB, goalId: string) {
  const current = new Set<string>()
  const items: Assessment[] = []
  for (const [id, run] of [...db.runs].reverse()) {
    const a = run.snapshot
    if (
      !a ||
      run.goalId !== goalId ||
      !accessible(db, goalId, a.evidenceRevisionIds) ||
      runStatus(db, id)?.state !== 'succeeded'
    )
      continue
    const item = structuredClone(a)
    for (const c of item.criteria) {
      if (
        run.outcome === 'historical' ||
        current.has(c.criterionVersionId) ||
        !db.goals.some((g) => g.goal.id === goalId && g.goal.revisionId === a.goalRevisionId) ||
        a.evidenceRevisionIds.some((er) => !db.evidence.some((e) => e.items[0]?.revisionId === er))
      )
        c.currentness = 'historical'
      else current.add(c.criterionVersionId)
    }
    items.push(item)
  }
  return items
}
export function assessmentHistory(db: DB, id: string, req: Request) {
  if (!accessible(db, id, [])) return problem(404)
  const params = new URL(req.url).searchParams
  const cursor = params.get('cursor') ?? '0',
    limit = params.get('limit') ?? '20'
  const rows = results(db, id)
  if (
    !/^\d+$/.test(cursor) ||
    !/^\d+$/.test(limit) ||
    Number(cursor) > rows.length ||
    Number(limit) < 1 ||
    Number(limit) > 100
  )
    return problem(400)
  const end = Number(cursor) + Number(limit)
  return json({
    items: rows.slice(Number(cursor), end),
    nextCursor: end < rows.length ? String(end) : null,
  })
}
