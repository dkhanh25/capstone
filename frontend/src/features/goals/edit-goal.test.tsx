import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { HttpResponse, http } from 'msw'
import { expect, it, vi } from 'vitest'
import { updateGoal } from '@/api/generated/uc01-goals'
import { renderWithProviders } from '@/test/render'
import { setup } from '../../../../contracts/uc01-goals/fixture.json'
import { db, server } from '../../../mocks/node'
import { GoalsPage } from './index'

async function edit() {
  const user = userEvent.setup()
  renderWithProviders(<GoalsPage search={{}} change={vi.fn()} />)
  // List selection renders the heading before the detail request enables editing.
  expect(await screen.findByRole('heading', { name: 'Kiểm thử phần mềm' })).toBeVisible()
  await user.click(await screen.findByLabelText('Thông tin và thao tác khác'))
  await user.click(await screen.findByRole('button', { name: 'Chỉnh mục tiêu' }))
  await user.click(screen.getByRole('button', { name: 'Chọn tiêu chí' }))
  const dialog = within(screen.getByRole('dialog'))
  return {
    user,
    dialog,
    title: dialog.getByLabelText(/Tên mục tiêu/),
    context: dialog.getByLabelText(/Bối cảnh/),
    minutes: dialog.getByLabelText(/Số phút/),
    save: dialog.getByRole('button', { name: 'Lưu thay đổi' }),
  }
}
it('prevents empty patches, clears optional fields explicitly and preserves revision history', async () => {
  const { user, title, context, minutes, save } = await edit()
  expect(save).toBeDisabled()
  expect(title).toHaveValue('Kiểm thử phần mềm')
  await user.clear(title)
  await user.click(save)
  await waitFor(() => expect(title).toHaveFocus())
  expect(db.previousRevisions.size).toBe(0)
  await user.type(title, 'Review API')
  await user.clear(context)
  await user.clear(minutes)
  await user.click(save)
  await waitFor(() => expect(db.goals[0]?.goal.revisionNo).toBe(4))
  expect(db.previousRevisions.get(setup.goal.revisionId)).toMatchObject({
    title: 'Kiểm thử phần mềm',
    minutesPerSession: 15,
    skillContext: 'API',
  })
  expect(db.goals[0]?.goal).toMatchObject({
    title: 'Review API',
    minutesPerSession: null,
    skillContext: null,
    criteria: setup.goal.criteria,
  })
  await user.click(screen.getByRole('button', { name: 'Tạm dừng' }))
  expect(await screen.findByRole('button', { name: 'Tiếp tục' })).toBeVisible()
  expect(db.previousRevisions.size).toBe(1)
})
it('compares a stale draft, merges only local edits and waits for explicit save', async () => {
  const { user, dialog, title, minutes, save } = await edit()
  await user.clear(title)
  await user.type(title, 'Local')
  await updateGoal('g1', { title: 'Remote', minutesPerSession: 40 }, { 'If-Match': setup.etag })
  await user.click(save)
  expect(await dialog.findByText('Remote')).toBeVisible()
  expect(title).toHaveValue('Local')
  expect(save).toBeDisabled()
  await user.click(dialog.getByRole('button', { name: 'Giữ phần tôi đã sửa' }))
  expect(title).toHaveValue('Local')
  expect(minutes).toHaveValue('40')
  expect(db.goals[0]?.goal.revisionNo).toBe(4)
  await user.click(save)
  await waitFor(() => expect(db.goals[0]?.goal.revisionNo).toBe(5))
  expect(db.goals[0]?.goal).toMatchObject({ title: 'Local', minutesPerSession: 40 })
})
it('retries a failed conflict read and can discard the draft without writing', async () => {
  const { user, dialog, title, save } = await edit()
  await user.type(title, ' edit')
  await updateGoal('g1', { title: 'Remote' }, { 'If-Match': setup.etag })
  server.use(
    http.get('*/api/v1/goals/g1', () => new HttpResponse(null, { status: 500 }), { once: true }),
  )
  await user.click(save)
  await user.click(await dialog.findByRole('button', { name: 'Tải lại bản mới nhất' }))
  await user.click(await dialog.findByRole('button', { name: 'Dùng bản mới nhất' }))
  expect(title).toHaveValue('Remote')
  expect(save).toBeDisabled()
  await user.click(dialog.getByRole('button', { name: 'Hủy' }))
  expect(await screen.findByRole('heading', { name: 'Remote' })).toBeVisible()
  expect(db.previousRevisions.size).toBe(1)
})
it('retains the draft and focuses a rejected field before retrying', async () => {
  const { user, minutes, save } = await edit()
  await user.clear(minutes)
  await user.type(minutes, '35')
  server.use(
    http.patch(
      '*/api/v1/goals/g1',
      () =>
        HttpResponse.json(
          {
            status: 422,
            code: 'invalid_goal',
            errors: [{ pointer: '#/minutesPerSession', detail: 'Kiểm tra thời lượng.' }],
          },
          { status: 422 },
        ),
      { once: true },
    ),
  )
  await user.click(save)
  await waitFor(() => expect(minutes).toHaveFocus())
  expect(minutes).toHaveValue('35')
  await user.click(save)
  expect(await screen.findByText('35 phút')).toBeVisible()
})
it('only marks assessments historical for context or target changes', async () => {
  const run = { created: 0, deadlineAt: '', goalId: 'g1', outcome: 'partial' as const }
  db.runs.set('run', run)
  await updateGoal(
    'g1',
    {
      title: 'Review API',
      minutesPerSession: 20,
      criteria: [
        { criterionVersionId: 'cv1', role: 'target' },
        { criterionVersionId: 'pcv1', role: 'exploration' },
      ],
    },
    { 'If-Match': setup.etag },
  )
  expect(run.outcome).toBe('partial')
  await updateGoal('g1', { skillContext: null }, { 'If-Match': '"g1-4"' })
  expect(run.outcome).toBe('historical')
  db.runs.set('next', { ...run, outcome: 'partial' })
  await updateGoal('g1', { criteria: [] }, { 'If-Match': '"g1-5"' })
  expect(db.runs.get('next')?.outcome).toBe('historical')
})
