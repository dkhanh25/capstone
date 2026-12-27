import { expect, it } from 'vitest'
import { confirmDeletion, getDeletionStatus, previewDeletion } from '@/api/generated/uc09-deletions'
import { createExport, downloadExport, getExport } from '@/api/generated/uc09-exports'
import { setup } from '../../../../contracts/uc09-deletions/fixture.json'
import { db } from '../../../mocks/node'

const key = () => ({ 'Idempotency-Key': crypto.randomUUID() })
it('UC09 retries an export once and withdraws it when the goal is deleted', async () => {
  const headers = key()
  const input = { scope: 'goal' as const, goalId: setup.goalId }
  const request = await createExport(input, headers)
  expect(await createExport(input, headers)).toEqual(request)
  await expect(createExport({ scope: 'account' }, headers)).rejects.toMatchObject({
    response: { status: 409 },
  })
  const preview = await previewDeletion({ scope: 'goal', targetId: input.goalId }, key())
  expect(preview.statusReceipt).toBeNull()
  expect((await getExport(request.id)).state).not.toBe('failed')
  await expect(getDeletionStatus(preview.requestId)).rejects.toMatchObject({
    response: { status: 404 },
  })
  const confirm = key()
  const payload = { previewId: preview.previewId, confirmed: true as const }
  const result = await confirmDeletion(payload, confirm)
  expect(await confirmDeletion(payload, confirm)).toEqual(result)
  expect((await getExport(request.id)).reason).toBe('source_removed')
  await expect(downloadExport(request.id)).rejects.toMatchObject({
    response: { status: 410, data: { code: 'export_withdrawn' } },
  })
  db.settings.session = 'other'
  await expect(getDeletionStatus(result.id)).rejects.toMatchObject({ response: { status: 404 } })
})
it('UC09 does not delete a changed revision', async () => {
  const first = db.goals[0]
  if (!first) throw Error('Missing goal')
  const preview = await previewDeletion({ scope: 'goal', targetId: first.goal.id }, key())
  first.version++
  await expect(
    confirmDeletion({ previewId: preview.previewId, confirmed: true }, key()),
  ).rejects.toMatchObject({ response: { status: 409, data: { code: 'deletion_preview_changed' } } })
  expect(db.goals).toContain(first)
})
