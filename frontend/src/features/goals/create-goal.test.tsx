import { focusManager } from '@tanstack/react-query'
import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { HttpResponse, http } from 'msw'
import { expect, it, vi } from 'vitest'
import { renderWithProviders } from '@/test/render'
import { db, server } from '../../../mocks/node'
import { GoalsPage } from './index'

async function openForm() {
  const user = userEvent.setup()
  const change = vi.fn()
  renderWithProviders(<GoalsPage search={{}} change={change} />)
  await user.click(await screen.findByRole('button', { name: 'Tạo mục tiêu' }))
  return {
    user,
    title: screen.getByLabelText(/Tên mục tiêu/),
    minutes: screen.getByLabelText(/Số phút/),
    context: screen.getByLabelText(/Bối cảnh/),
    save: screen.getByRole('button', { name: 'Lưu mục tiêu' }),
  }
}

it('creates a manual goal with unknown context and time from an empty list', async () => {
  db.goals = []
  const { user, title, save } = await openForm()
  await user.type(title, '  Review code  ')
  await user.click(save)
  expect(await screen.findByRole('heading', { name: 'Review code' })).toBeVisible()
  expect(db.goals).toHaveLength(1)
  expect(db.goals[0]?.goal).toMatchObject({
    title: 'Review code',
    skillContext: null,
    minutesPerSession: null,
    criteria: [],
    revisionNo: 1,
    state: 'active',
  })
  expect(db.runs.size).toBe(0)
})

it('focuses the first invalid field and prevents invalid writes', async () => {
  const { user, title, minutes, save } = await openForm()
  await user.type(title, '  ')
  await user.type(minutes, '1.5')
  await user.click(save)
  await waitFor(() => expect(title).toHaveFocus())
  expect(title).toHaveAccessibleDescription('Nhập tên mục tiêu.')
  expect(minutes).toHaveAccessibleDescription(/số phút nguyên/)
  await user.type(title, 'Build')
  await user.clear(minutes)
  await user.type(minutes, '0')
  await user.click(save)
  await waitFor(() => expect(minutes).toHaveFocus())
  expect(db.receipts.size).toBe(0)
})

it('retains the draft and maps a server validation pointer to its field', async () => {
  const { user, title, minutes, context, save } = await openForm()
  server.use(
    http.post(
      '*/api/v1/goals',
      () =>
        HttpResponse.json(
          {
            status: 422,
            code: 'invalid_goal',
            errors: [{ pointer: '#/skillContext', detail: 'Kiểm tra bối cảnh.' }],
          },
          { status: 422 },
        ),
      { once: true },
    ),
  )
  await user.type(title, 'Review')
  await user.type(context, 'API')
  await user.type(minutes, '25')
  await user.click(save)
  await waitFor(() => expect(context).toHaveFocus())
  expect(context).toHaveAccessibleDescription('Kiểm tra bối cảnh.')
  expect(title).toHaveValue('Review')
  expect(minutes).toHaveValue('25')
  await user.type(context, ' REST')
  await user.click(save)
  expect(await screen.findByRole('heading', { name: 'Review' })).toBeVisible()
  expect(db.goals[0]?.goal).toMatchObject({ skillContext: 'API REST', minutesPerSession: 25 })
})

it('keeps the draft on conflict and uses a fresh key for an edited request', async () => {
  const { user, title, save } = await openForm()
  let priorKey: string | null = null
  server.use(
    http.post(
      '*/api/v1/goals',
      ({ request }) => {
        priorKey = request.headers.get('idempotency-key')
        return HttpResponse.json({ status: 409, code: 'idempotency_conflict' }, { status: 409 })
      },
      { once: true },
    ),
  )
  await user.type(title, 'Review')
  await user.click(save)
  expect(await screen.findByRole('alert')).toHaveTextContent('Yêu cầu bị trùng')
  expect(title).toHaveValue('Review')
  expect(save).toBeDisabled()
  await user.type(title, ' API')
  db.settings.delay = 100
  await user.click(save)
  expect(save).toBeDisabled()
  expect(await screen.findByRole('heading', { name: 'Review API' })).toBeVisible()
  expect(priorKey).toBeTruthy()
  expect(db.receipts.has(`createGoal:${priorKey}`)).toBe(false)
})

it('keeps the draft if the background list refresh fails', async () => {
  const { user, title, save } = await openForm()
  await user.type(title, 'Review API')
  server.use(
    http.get(
      '*/api/v1/goals',
      () => HttpResponse.json({ status: 500, code: 'internal_error' }, { status: 500 }),
      { once: true },
    ),
  )
  try {
    focusManager.setFocused(false)
    focusManager.setFocused(true)
    await screen.findByText(/Không tải được dữ liệu/)
    expect(title).toHaveValue('Review API')
    await user.click(save)
    expect(await screen.findByRole('heading', { name: 'Review API' })).toBeVisible()
  } finally {
    focusManager.setFocused(undefined)
  }
})
