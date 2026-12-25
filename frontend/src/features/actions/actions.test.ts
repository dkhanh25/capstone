import { expect, it } from 'vitest'
import { listGoalActions, transitionAction, updateAction } from '@/api/generated/uc05-actions'
import { appendManualAction, recordActionResult } from '@/api/generated/uc05-progress'
import { scenarios } from '../../../../contracts/uc05-progress/fixture.json'
import { db } from '../../../mocks/node'

const key = { 'Idempotency-Key': 'manual' }
async function create() {
  const input = { ...scenarios.append.request.body, expectedPlanRevisionId: null }
  const saved = await appendManualAction('g2', input, key)
  expect(await appendManualAction('g2', input, key)).toEqual(saved)
  const list = await listGoalActions('g2')
  const item = list.items[0]
  if (!item) throw Error('Missing action')
  expect(list.items).toHaveLength(1)
  return item
}
it('pins result revision, rotates ETags and rejects stale edits and wrong result revisions', async () => {
  const a = await create()
  const headers = { ...key, 'If-Match': a.etag }
  const submit = () => recordActionResult(a.id, { note: 'Done' }, headers)
  const result = await submit()
  expect(await submit()).toEqual(result)
  expect(db.actionResults.get(a.id)).toHaveLength(1)
  await expect(updateAction(a.id, { task: 'new' }, headers)).rejects.toMatchObject({
    response: { status: 412 },
  })
  const current = (await listGoalActions('g2')).items[0]
  if (!current) throw Error('Missing action')
  const changed = await updateAction(a.id, { task: 'new' }, { 'If-Match': current.etag })
  expect(changed.action.latestResult).toEqual(result)
  expect(changed.action.revisionId).not.toBe(result.actionRevisionId)
  await expect(
    transitionAction(
      a.id,
      { event: 'complete', resultId: result.id },
      { 'If-Match': changed.action.etag },
    ),
  ).rejects.toMatchObject({ response: { status: 422 } })
  db.settings.session = 'other'
  await expect(submit()).rejects.toMatchObject({ response: { status: 404 } })
})
it('rejects foreign evidence, preserves skipped reasons and supports off-platform completion', async () => {
  const a = await create()
  const h = { 'If-Match': a.etag }
  await expect(
    recordActionResult(a.id, { evidenceRevisionId: 'er8' }, { ...key, ...h }),
  ).rejects.toMatchObject({ response: { status: 404 } })
  await expect(transitionAction(a.id, { event: 'resume' }, h)).rejects.toMatchObject({
    response: { status: 409 },
  })
  const skipped = await transitionAction(a.id, { event: 'skip', reason: 'Busy' }, h)
  expect(skipped.action.stateReason).toBe('Busy')
  const reopened = await transitionAction(
    a.id,
    { event: 'reopen' },
    { 'If-Match': skipped.action.etag },
  )
  const done = await transitionAction(
    a.id,
    { event: 'complete', result: { note: 'Done externally' } },
    { 'If-Match': reopened.action.etag },
  )
  expect(done.action.state).toBe('completed')
  expect(done.planRevisionId).toBe(skipped.planRevisionId)
  expect(db.runs.size).toBe(0)
})
