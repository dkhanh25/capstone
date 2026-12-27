import { expect, it } from 'vitest'
import { responseHeaders } from '@/api'
import { listCheckpoints } from '@/api/generated/uc08a-checkpoints'
import { getReminder, listReminderDeliveries, saveReminder } from '@/api/generated/uc08a-reminders'
import { setup } from '../../../../contracts/uc08a-reminders/fixture.json'
import { db } from '../../../mocks/node'

it('FR13 includes the start, excludes the end and filters inactive or foreign goals', async () => {
  const value = { ...setup.reminder, state: 'enabled' as const }
  db.reminders.set(value.goalId, value)
  const from = value.dueAt
  const to = new Date(Date.parse(from) + 60000).toISOString()
  expect((await listCheckpoints({ from, to })).items).toHaveLength(1)
  expect((await listCheckpoints({ from: setup.clock, to: from })).items).toHaveLength(0)
  db.settings.session = 'other'
  expect((await listCheckpoints({ from, to })).items).toHaveLength(0)
  await expect(getReminder(value.goalId)).rejects.toMatchObject({ response: { status: 404 } })
  db.settings.session = 'owner'
  const goal = db.goals.find((g) => g.goal.id === value.goalId)
  if (!goal) throw Error('Missing goal')
  goal.goal.state = 'paused'
  expect((await listCheckpoints({ from, to })).items).toHaveLength(0)
})
it('FR13 guards schedule versions, suppresses older mail and rejects a DST gap', async () => {
  const id = setup.goalId
  const original = await getReminder(id)
  expect(original.emailOptIn).toBe(false)
  const headers = { 'If-Match': String(responseHeaders(original)?.etag) }
  const body = {
    state: 'enabled' as const,
    localDueAt: '2099-01-03T11:00:00',
    timezone: 'Asia/Bangkok',
    emailOptIn: true,
  }
  await expect(
    saveReminder(
      id,
      { ...body, localDueAt: '2030-03-10T02:30:00', timezone: 'America/New_York' },
      headers,
    ),
  ).rejects.toMatchObject({ response: { status: 422 } })
  const first = await saveReminder(id, body, headers)
  expect(Date.parse(first.dueAt ?? '')).toBe(Date.parse('2099-01-03T04:00:00Z'))
  await expect(saveReminder(id, body, headers)).rejects.toMatchObject({ response: { status: 412 } })
  await saveReminder(
    id,
    { ...body, emailOptIn: false },
    { 'If-Match': String(responseHeaders(first)?.etag) },
  )
  expect((await listReminderDeliveries(first.id)).items.map((d) => d.state)).toEqual(['suppressed'])
})
