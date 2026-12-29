import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it, vi } from 'vitest'
import { listGoalActions, updateAction } from '@/api/generated/uc05-actions'
import { renderWithProviders } from '@/test/render'
import { angleIndex, needleAngle, stops } from './dial'
import { DurationButton } from './duration-button'

it('snaps each pointer angle to the corresponding non-linear minute stop', () => {
  const points = [
    [-1, 1],
    [-1, 0],
    [-1, -1],
    [0, -1],
    [1, -1],
    [1, 0],
    [1, 1],
  ]
  expect(points.map(([x = 0, y = 0]) => stops[angleIndex(x, y)])).toEqual([
    5, 10, 15, 20, 30, 45, 60,
  ])
  expect(angleIndex(-0.1, 1)).toBe(0)
  expect(angleIndex(0.1, 1)).toBe(6)
})
async function current() {
  const row = (await listGoalActions('g1')).items.find((a) => a.id === 'a3')
  if (!row) throw Error('Missing step')
  return row
}
it('previews with arrow keys, discards on Escape and patches only minutes on save', async () => {
  const user = userEvent.setup()
  const before = await current()
  const refresh = vi.fn(async () => {})
  renderWithProviders(<DurationButton action={before} refresh={refresh} />)
  const trigger = screen.getByRole('button', { name: /Chỉnh thời lượng/ })
  await user.click(trigger)
  const slider = await screen.findByRole('slider')
  const field = screen.getByRole('spinbutton', { name: 'Số phút' })
  await user.clear(field)
  await user.type(field, '23')
  expect(slider).toHaveAttribute('aria-valuetext', '23 phút')
  expect(needleAngle(23)).toBeCloseTo(58.5)
  slider.focus()
  await user.keyboard('{ArrowRight}')
  expect(slider).toHaveAttribute('aria-valuetext', '30 phút')
  await user.keyboard('{Escape}')
  expect(screen.queryByRole('dialog')).toBeNull()
  expect(refresh).not.toHaveBeenCalled()
  await user.click(trigger)
  expect(await screen.findByRole('slider')).toHaveAttribute(
    'aria-valuetext',
    `${before.step.estimatedMinutes} phút`,
  )
  await user.clear(screen.getByRole('spinbutton'))
  await user.type(screen.getByRole('spinbutton'), '27')
  await user.click(screen.getByRole('button', { name: 'Lưu thời lượng' }))
  await waitFor(() => expect(refresh).toHaveBeenCalledTimes(1))
  expect(await current()).toMatchObject({
    state: before.state,
    step: { ...before.step, estimatedMinutes: 27 },
  })
})
it('blocks a stale duration update without discarding the selected stop', async () => {
  const user = userEvent.setup()
  const action = await current()
  const refresh = vi.fn(async () => {})
  renderWithProviders(<DurationButton action={action} refresh={refresh} />)
  await user.click(screen.getByRole('button', { name: /Chỉnh thời lượng/ }))
  const dial = await screen.findByRole('slider')
  dial.focus()
  await user.keyboard('{End}')
  await updateAction(action.id, { estimatedMinutes: 10 }, { 'If-Match': action.etag })
  await user.click(screen.getByRole('button', { name: 'Lưu thời lượng' }))
  expect(await screen.findByRole('alert')).toHaveTextContent('Bước đã thay đổi')
  expect(screen.getByRole('spinbutton')).toHaveValue(60)
  expect(screen.getByRole('button', { name: 'Lưu thời lượng' })).toBeDisabled()
  expect((await current()).step.estimatedMinutes).toBe(10)
})

it('advances one detent on click, wraps at the end and rejects invalid manual values', async () => {
  const user = userEvent.setup()
  const step = await current()
  renderWithProviders(<DurationButton action={step} refresh={async () => {}} />)
  await user.click(screen.getByRole('button', { name: /Chỉnh thời lượng/ }))
  const dial = await screen.findByRole('slider')
  const field = screen.getByRole('spinbutton')
  const save = screen.getByRole('button', { name: 'Lưu thời lượng' })
  await user.clear(field)
  expect(save).toBeDisabled()
  await user.type(field, '61')
  expect(save).toBeDisabled()
  await user.clear(field)
  await user.type(field, '20')
  dial.focus()
  await user.keyboard('{Enter}')
  expect(field).toHaveValue(30)
  await user.keyboard('{End} ')
  expect(field).toHaveValue(5)
})
