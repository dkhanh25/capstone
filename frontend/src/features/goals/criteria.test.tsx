import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it, vi } from 'vitest'
import { getGoal, updateGoal } from '@/api/generated/uc01-goals'
import { renderWithProviders } from '@/test/render'
import { setup } from '../../../../contracts/uc01-goals/fixture.json'
import { db } from '../../../mocks/node'
import { GoalsPage } from './index'

async function open(create = false) {
  const user = userEvent.setup()
  renderWithProviders(<GoalsPage search={{}} change={vi.fn()} />)
  await user.click(
    await screen.findByRole('button', { name: create ? 'Tạo mục tiêu' : 'Chỉnh sửa' }),
  )
  const dialog = within(screen.getByRole('dialog'))
  const click = async (name: string | RegExp) =>
    user.click(await dialog.findByRole('button', { name }))
  if (create) await user.type(dialog.getByLabelText(/Tên mục tiêu/), 'Review')
  return { user, dialog, click }
}

it('selects a single shared version, keeps its role and adds a personal target', async () => {
  const { user, dialog, click } = await open(true)
  await click('Bộ tiêu chí chung')
  await click(/^Chọn .* phiên bản 0.1$/)
  await user.selectOptions(dialog.getByRole('combobox'), 'exploration')
  await click(/^Đổi phiên bản .* phiên bản 0.2$/)
  expect(dialog.getByRole('combobox')).toHaveValue('exploration')
  await click('Cá nhân')
  await user.type(dialog.getByLabelText('ID tiêu chí cá nhân'), 'pc1{Enter}')
  await click(/^Chọn .* phiên bản 2$/)
  await click('Lưu mục tiêu')
  expect(await screen.findByRole('heading', { name: 'Review' })).toBeVisible()
  expect(db.goals[0]?.goal.criteria).toMatchObject([
    { criterionVersionId: 'cv2', scope: 'shared', role: 'exploration', versionLabel: '0.2' },
    { criterionVersionId: 'pcv2', scope: 'personal', role: 'target', versionLabel: '2' },
  ])
})

it('preserves the goal while retrying a catalog read and replacing a retired choice', async () => {
  const { dialog, click } = await open(true)
  db.settings.failure = '500'
  await click('Bộ tiêu chí chung')
  await click('Thử lại')
  await click(/^Chọn .* phiên bản 0.1$/)

  db.retired.add('cv1')
  await click('Lưu mục tiêu')
  expect(await dialog.findByRole('alert')).toHaveTextContent('ngừng cho chọn mới')
  expect(dialog.getByLabelText(/Tên mục tiêu/)).toHaveValue('Review')
  await waitFor(() =>
    expect(dialog.queryByRole('button', { name: /^Đã chọn .* phiên bản 0.1$/ })).toBeNull(),
  )
  await click(/^Đổi phiên bản .* phiên bản 0.2$/)
  await click('Lưu mục tiêu')
  await screen.findByRole('heading', { name: 'Review' })
  expect(db.goals[0]?.goal.criteria[0]?.criterionVersionId).toBe('cv2')
})

it('retains another tab’s added pin when only the local role changed', async () => {
  const { user, dialog, click } = await open()
  await user.selectOptions(dialog.getByRole('combobox'), 'exploration')
  await updateGoal(
    'g1',
    {
      criteria: [
        { criterionVersionId: 'cv1', role: 'target' },
        { criterionVersionId: 'pcv1', role: 'target' },
      ],
    },
    { 'If-Match': setup.etag },
  )
  await click('Lưu thay đổi')
  await click('Giữ phần tôi đã sửa')
  expect(dialog.getAllByRole('combobox')).toHaveLength(2)
  await click('Lưu thay đổi')
  await screen.findByText('Bản sửa đổi 5')
  expect(db.goals[0]?.goal.criteria).toEqual(
    expect.arrayContaining([
      expect.objectContaining({ criterionVersionId: 'pcv1', role: 'target' }),
      expect.objectContaining({ criterionVersionId: 'cv1', role: 'exploration' }),
    ]),
  )
})

it('handles absent personal criteria, removes selections and returns to manual work', async () => {
  const { user, dialog, click } = await open()
  await click('Cá nhân')
  await user.type(dialog.getByLabelText('ID tiêu chí cá nhân'), 'missing{Enter}')
  expect(await dialog.findByRole('alert')).toHaveTextContent('Không tìm thấy')
  await click(/^Bỏ /)
  await click('Lưu thay đổi')
  await screen.findByText('Bản sửa đổi 4')
  expect(db.goals[0]?.goal.criteria).toEqual([])
})
it('keeps retired pins readable without advancing the revision on reads', async () => {
  db.retired.add('cv1')
  const before = db.goals[0]?.goal
  expect((await getGoal('g1')).criteria[0]?.selectable).toBe(false)
  expect(db.goals[0]?.goal).toBe(before)
  const updated = await updateGoal(
    'g1',
    { criteria: [{ criterionVersionId: 'cv1', role: 'exploration' }] },
    { 'If-Match': setup.etag },
  )
  expect(updated.criteria[0]).toMatchObject({
    criterionVersionId: 'cv1',
    selectable: false,
    role: 'exploration',
  })
})
