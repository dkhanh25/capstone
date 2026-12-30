import { http } from 'msw'
import { z } from 'zod'
import { scenarios } from '../../../contracts/uc00-accounts/fixture.json'
import { type DB, runStatus } from '../db/create-db'
import { access } from './access'
import { actionWrite } from './actions'
import { accessible, applicable, assessmentHistory, snapshot } from './assessments'
import { catalog } from './catalog'
import { dispute } from './dispute'
import { evidence } from './evidence'
import { feedback } from './feedback'
import { goalInput, goals } from './goals'
import { admitMapping, mapping } from './mapping'
import { archivePersonal, personalCriteria, writePersonal } from './personal'
import { planning } from './planning'
import { privacy } from './privacy'
import { json, problem } from './responses'
import { reviews } from './reviews'
import { schedule } from './schedule'
import { admitPlan, listSuggestions, planStatus } from './suggestions'

const operations = [
  ['GET', '/goals/:id/suggestions', 'listGoalSuggestions'],
  ['GET', '/goals/:id/priorities', 'getPriorityOrder'],
  ['POST', '/suggestions/:id/feedback', 'recordSuggestionFeedback'],
  ['POST', '/catalog/criteria', 'createCriterion'],
  ['POST', '/catalog/criteria/:id/versions', 'createCriterionVersion'],
  ['PATCH', '/catalog/versions/:id', 'updateCriterionDraft'],
  ['POST', '/catalog/versions/:id/reviews', 'reviewCriterionDraft'],
  ['POST', '/catalog/versions/:id/publish', 'publishCriterionVersion'],
  ['POST', '/catalog/versions/:id/retire', 'retireCriterionVersion'],
  ['POST', '/exports', 'createExport'],
  ['GET', '/exports/:id', 'getExport'],
  ['GET', '/exports/:id/download', 'downloadExport'],
  ['POST', '/deletion-previews', 'previewDeletion'],
  ['POST', '/deletion-requests', 'confirmDeletion'],
  ['GET', '/deletion-requests/:id', 'getDeletionStatus'],
  ['GET', '/checkpoints', 'listCheckpoints'],
  ['GET', '/goals/:id/reminder', 'getReminder'],
  ['PUT', '/goals/:id/reminder', 'saveReminder'],
  ['GET', '/reminders/:id/deliveries', 'listReminderDeliveries'],
  ['POST', '/accounts', 'registerAccount'],
  ['PATCH', '/accounts/current', 'updateCurrentAccount'],
  ['POST', '/email-verifications', 'requestEmailVerification'],
  ['POST', '/email-verifications/:id/confirm', 'confirmEmailVerification'],
  ['POST', '/recoveries', 'requestRecovery'],
  ['POST', '/recoveries/:id/confirm', 'confirmRecovery'],
  ['POST', '/sessions', 'createSession'],
  ['POST', '/personal-criteria', 'createPersonalCriterion'],
  ['POST', '/personal-criteria/:id/versions', 'createPersonalCriterionVersion'],
  ['POST', '/goals/:id/reviews', 'createGoalReview'],
  ['GET', '/goals/:id/history', 'listGoalHistory'],
  ['GET', '/goals/:id/resume', 'getGoalResume'],
  ['POST', '/goals/:id/actions', 'appendManualAction'],
  ['PATCH', '/actions/:id', 'updateAction'],
  ['POST', '/actions/:id/transitions', 'transitionAction'],
  ['POST', '/actions/:id/results', 'recordActionResult'],
  ['GET', '/assessments/:id/gaps', 'listAssessmentGaps'],
  ['GET', '/goals/:id/actions', 'listGoalActions'],
  ['POST', '/goals/:id/priorities', 'selectAssessmentPriority'],
  ['POST', '/goals/:id/plan-revisions', 'savePlanStepDraft'],
  ['POST', '/assessments/:id/disputes', 'recordAssessmentDispute'],
  ['GET', '/goals/:id/assessments', 'listGoalAssessments'],
  ['GET', '/inference-runs/:id/mapping-proposals', 'listMappingProposals'],
  ['POST', '/mapping-proposals/:id/decisions', 'recordMappingDecision'],
  ['POST', '/inference-runs/:id/cancel', 'cancelInferenceRun'],
  ['GET', '/sessions/current', 'getCurrentSession'],
  ['DELETE', '/sessions/current', 'endCurrentSession'],
  ['GET', '/catalog/criteria', 'listPublishedCriteria'],
  ['GET', '/personal-criteria/:id/versions', 'listPersonalCriterionVersions'],
  ['GET', '/personal-criteria', 'listPersonalCriteria'],
  ['POST', '/personal-criteria/:id/archive', 'archivePersonalCriterion'],
  ['GET', '/goals/:id/evidence', 'listEvidence'],
  ['POST', '/goals/:id/evidence', 'createEvidence'],
  ['PATCH', '/evidence/:id', 'updateEvidence'],
  ['GET', '/evidence/:id/revisions', 'listEvidenceRevisions'],
  ['GET', '/goals', 'listGoals'],
  ['POST', '/goals', 'createGoal'],
  ['GET', '/goals/:id', 'getGoal'],
  ['PATCH', '/goals/:id', 'updateGoal'],
  ['POST', '/goals/:id/transitions', 'transitionGoal'],
  ['POST', '/goals/:id/inference-runs', 'createAssessmentRun'],
  ['GET', '/inference-runs/:id', 'getAssessmentRun'],
] as const
export function identify(req: Request) {
  const path = new URL(req.url).pathname.slice('/api/v1'.length)
  const route = operations.find(
    ([method, pattern]) =>
      method === req.method &&
      new RegExp(`^${pattern.replace(':id', '[a-zA-Z0-9_-]+')}$`).test(path),
  )
  return {
    operation: route?.[2],
    path: route?.[1] ?? 'unknown',
    id: path.split('/')[path.startsWith('/catalog/') ? 3 : 2],
  }
}
const scope = z.strictObject({
  taskKind: z.literal('assessment'),
  goalRevisionId: z.string(),
  evidenceRevisionIds: z.array(z.string()).min(1),
  criterionVersionIds: z.array(z.string()).min(1),
  mappingDecisionIds: z.array(z.string()),
})
async function respond(db: DB, req: Request) {
  const { operation, id } = identify(req)
  if (!operation) return problem(501)
  const { delay, failure, session } = db.settings
  db.settings.failure = 'none'
  if (delay) await new Promise((resolve) => setTimeout(resolve, delay))
  if (failure === 'offline') return Response.error()
  if (failure !== 'none') return problem(Number(failure))
  if (
    operation === 'getDeletionStatus' ||
    operation === 'createExport' ||
    operation === 'getExport' ||
    operation === 'downloadExport' ||
    operation === 'previewDeletion' ||
    operation === 'confirmDeletion'
  )
    return privacy(db, req, id, operation)
  const publicResponse = await access(db, operation, id, req)
  if (publicResponse) return publicResponse
  if (session === 'expired') return problem(401)
  if (
    [
      'createCriterion',
      'createCriterionVersion',
      'updateCriterionDraft',
      'reviewCriterionDraft',
      'publishCriterionVersion',
      'retireCriterionVersion',
    ].includes(operation)
  )
    return catalog(db, req, operation, id)
  if (operation === 'updateCurrentAccount') {
    const input = z
      .strictObject({ displayName: z.string().trim().min(1) })
      .safeParse(await req.json())
    if (!input.success) return problem(422, 'invalid_input', 'displayName')
    db.displayNames[session] = input.data.displayName
  }
  if (operation === 'getCurrentSession' || operation === 'updateCurrentAccount')
    return json({
      ...scenarios.restore.response.body,
      roles:
        session === 'owner' && db.settings.role === 'operator'
          ? ['learner', 'operator']
          : ['learner'],
      displayName: db.displayNames[session],
      accountId: session === 'owner' ? 'owner-1' : 'owner-2',
      idleExpiresAt: new Date(Date.now() + 1800000),
      absoluteExpiresAt: new Date(Date.now() + 86400000),
    })
  if (operation === 'endCurrentSession') {
    db.settings.session = 'expired'
    return new Response(null, { status: 204 })
  }
  if (operation === 'createPersonalCriterion' || operation === 'createPersonalCriterionVersion') {
    if (session === 'other') return problem(404)
    return writePersonal(db, req, id)
  }
  if (operation === 'archivePersonalCriterion') {
    const row = id && session === 'owner' ? archivePersonal(db, id) : undefined
    return row ? json(row) : problem(404)
  }
  if (
    operation === 'listPublishedCriteria' ||
    operation === 'listPersonalCriteria' ||
    operation === 'listPersonalCriterionVersions'
  ) {
    const state = new URL(req.url).searchParams.get('state')
    const rows =
      operation === 'listPublishedCriteria'
        ? db.published.filter((c) => !db.retired.has(c.criterionVersionId))
        : operation === 'listPersonalCriteria'
          ? session === 'owner'
            ? personalCriteria(db).filter((c) => !state || c.state === state)
            : []
          : db.personal.filter((c) => c.id === id)
    if (operation === 'listPersonalCriterionVersions' && (session === 'other' || !rows.length))
      return problem(404)
    const params = new URL(req.url).searchParams
    const cursor = params.get('cursor') ?? '0'
    const limit = params.get('limit') ?? '20'
    const start = Number(cursor)
    if (
      !/^[0-9]+$/.test(cursor) ||
      !Number.isSafeInteger(start) ||
      start > rows.length ||
      !/^[0-9]+$/.test(limit) ||
      Number(limit) < 1 ||
      Number(limit) > 100
    )
      return problem(400)
    const end = start + Number(limit)
    return json({
      items: rows.slice(start, end),
      nextCursor: end < rows.length ? String(end) : null,
    })
  }
  if (
    operation === 'listCheckpoints' ||
    operation === 'getReminder' ||
    operation === 'saveReminder' ||
    operation === 'listReminderDeliveries'
  )
    return schedule(db, req, id, operation)
  if (session === 'other')
    return operation === 'listGoals' ? json({ items: [], nextCursor: null }) : problem(404)
  if (id && ['updateAction', 'transitionAction', 'recordActionResult'].includes(operation))
    return actionWrite(db, req, id, operation)
  if (id && operation === 'recordSuggestionFeedback') return feedback(db, req, id)
  if (id && ['createGoalReview', 'listGoalHistory', 'getGoalResume'].includes(operation))
    return reviews(db, req, id, operation)
  if (id && operation === 'listGoalSuggestions') return listSuggestions(db, req, id)
  if (
    id &&
    db.planRuns.has(id) &&
    (operation === 'cancelInferenceRun' || operation === 'getAssessmentRun')
  )
    return planStatus(db, id, operation === 'cancelInferenceRun')
  if (id && operation === 'listGoalAssessments') return assessmentHistory(db, id, req)
  if (
    id &&
    db.runs.has(id) &&
    (operation === 'cancelInferenceRun' || operation === 'getAssessmentRun')
  ) {
    const run = db.runs.get(id)
    if (!run || !accessible(db, run.goalId, run.evidenceRevisionIds ?? [])) return problem(404)
    if (operation === 'cancelInferenceRun' && runStatus(db, id)?.state === 'pending') {
      run.cancelRequested = true
      run.outcome = 'canceled'
    }
    return json(runStatus(db, id))
  }
  if (id && operation === 'recordAssessmentDispute') return dispute(db, req, id)
  if (
    id &&
    [
      'getPriorityOrder',
      'listAssessmentGaps',
      'listGoalActions',
      'selectAssessmentPriority',
      'savePlanStepDraft',
      'appendManualAction',
    ].includes(operation)
  )
    return planning(db, req, id, operation)
  if (operation.includes('Evidence') && id) return evidence(db, req, id)
  if (
    id &&
    (operation === 'listMappingProposals' ||
      operation === 'recordMappingDecision' ||
      operation === 'cancelInferenceRun' ||
      (operation === 'getAssessmentRun' && db.mappings.has(id)))
  )
    return mapping(db, req, id, operation)
  if (operation === 'getAssessmentRun') {
    const result = runStatus(db, id ?? '')
    return result ? json(result) : problem(404)
  }
  const body: unknown = req.method === 'GET' ? null : await req.json().catch(() => null)
  if (
    operation === 'createAssessmentRun' &&
    id &&
    body &&
    typeof body === 'object' &&
    'taskKind' in body &&
    (body.taskKind === 'mapping' || body.taskKind === 'plan')
  )
    return body.taskKind === 'plan' ? admitPlan(db, req, id, body) : admitMapping(db, req, id, body)
  if (operation !== 'createGoal' && operation !== 'createAssessmentRun')
    return goals(db, req, id, body)
  const key = req.headers.get('idempotency-key')
  if (!key || !/^[A-Za-z0-9._:-]+$/.test(key)) return problem(400)
  const receiptKey = `${operation}:${key}`
  if (operation === 'createGoal') {
    if (key.length > 128) return problem(400)
    if (req.headers.get('content-type')?.split(';')[0]?.trim().toLowerCase() !== 'application/json')
      return problem(415, 'unsupported_media_type')
  }
  const parsed = operation === 'createAssessmentRun' ? scope.safeParse(body) : undefined
  if (parsed?.success) {
    for (const field of [
      'criterionVersionIds',
      'mappingDecisionIds',
      'evidenceRevisionIds',
    ] as const) {
      const ids = parsed.data[field]
      if (new Set(ids).size !== ids.length) return problem(422, 'invalid_input', `#/${field}`)
    }
  }
  const normalized = parsed?.success
    ? {
        ...parsed.data,
        evidenceRevisionIds: parsed.data.evidenceRevisionIds.sort(),
        criterionVersionIds: parsed.data.criterionVersionIds.sort(),
        mappingDecisionIds: parsed.data.mappingDecisionIds.sort(),
      }
    : (goalInput.safeParse(body).data ?? body)
  const hash = JSON.stringify([id, normalized])
  if (parsed?.success && id && !accessible(db, id, parsed.data.evidenceRevisionIds))
    return problem(404)
  if (
    parsed?.success &&
    parsed.data.criterionVersionIds.some(
      (version) =>
        !db.goals.some((row) => row.goal.criteria.some((c) => c.criterionVersionId === version)) &&
        !db.published.some((c) => c.criterionVersionId === version) &&
        !db.personal.some((c) => c.versionId === version),
    )
  )
    return problem(404)
  if (parsed?.success && parsed.data.mappingDecisionIds.length) {
    const owner = db.goals.find((row) => row.goal.id === id)
    if (!owner || !applicable(db, owner.goal, parsed.data)) return problem(404)
  }
  const receipt = db.receipts.get(receiptKey)
  if (receipt) return receipt.hash === hash ? receipt.response.clone() : problem(409)
  let response: Response
  if (operation === 'createGoal') response = goals(db, req, id, body)
  else {
    const goal = db.goals.find((row) => row.goal.id === id)
    if (!goal) return problem(404)
    if (!parsed?.success) return problem(422, 'invalid_input')
    if (goal.goal.revisionId !== parsed.data.goalRevisionId)
      return problem(422, 'invalid_scope', '#/goalRevisionId')
    const { taskKind: _, ...acceptedScope } = parsed.data
    if (acceptedScope.criterionVersionIds.length > 6 || !applicable(db, goal.goal, acceptedScope))
      return problem(422, 'invalid_scope', '#/criterionVersionIds')
    const current = db.evidence.filter((row) => row.goalId === id).map((row) => row.items[0])
    const selected = current.filter(
      (item) => item && acceptedScope.evidenceRevisionIds.includes(item.revisionId),
    )
    if (
      selected.length !== acceptedScope.evidenceRevisionIds.length ||
      selected.length > 5 ||
      selected.reduce((total, item) => total + Array.from(item?.text ?? '').length, 0) > 20000
    )
      return problem(422, 'invalid_scope', '#/evidenceRevisionIds')
    const runId = `r${++db.next}`
    const deadlineAt = new Date(Date.now() + 120000).toISOString()
    db.runs.set(runId, {
      snapshot: snapshot(db, goal.goal, acceptedScope, runId),
      created: Date.now(),
      deadlineAt,
      outcome: db.settings.outcome,
      goalId: goal.goal.id,
      evidenceRevisionIds: acceptedScope.evidenceRevisionIds,
    })
    response = json({ id: runId, state: 'pending', acceptedScope, deadlineAt }, 202, {
      Location: `/api/v1/inference-runs/${runId}`,
    })
  }
  if (response.ok) db.receipts.set(receiptKey, { response: response.clone(), hash })
  return response
}
export function handlers(db: DB) {
  return [http.all('*/api/v1/*', ({ request }) => respond(db, request))]
}
