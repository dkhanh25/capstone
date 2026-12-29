import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it, vi } from 'vitest'
import {
  createPersonalCriterion,
  createPersonalCriterionVersion,
  listPersonalCriterionVersions,
} from '@/api/generated/uc11-personal-criteria'
import { renderWithProviders } from '@/test/render'
import { scenarios } from '../../../../contracts/uc11-personal-criteria/fixture.json'
import { db } from '../../../mocks/node'
import { CriteriaPage } from './index'

it('replays creation and append without duplicating versions, then rejects a different intent', async () => {
  const { body, headers } = scenarios.create.request
  const create = () => createPersonalCriterion(body, headers)
  const first = await create()
  expect(await create()).toEqual(first)
  await expect(
    createPersonalCriterion({ ...body, title: 'Changed' }, headers),
  ).rejects.toMatchObject({ response: { status: 409 } })
  const data = { ...scenarios.appendVersion.request.body, expectedVersionId: first.versionId }
  const append = () => createPersonalCriterionVersion(first.id, data, headers)
  const second = await append()
  expect(await append()).toEqual(second)
  expect((await listPersonalCriterionVersions(first.id)).items).toEqual([second, first])
  await expect(
    createPersonalCriterionVersion(first.id, data, { 'Idempotency-Key': 'new' }),
  ).rejects.toMatchObject({ response: { status: 409, data: { code: 'criterion_changed' } } })
  db.settings.session = 'other'
  await expect(append()).rejects.toMatchObject({ response: { status: 404 } })
  await expect(listPersonalCriterionVersions(first.id)).rejects.toMatchObject({
    response: { status: 404 },
  })
})
it('rejects missing conditions and exposes only published versions', async () => {
  await expect(
    createPersonalCriterion(
      { ...scenarios.create.request.body, conditions: [] },
      scenarios.create.request.headers,
    ),
  ).rejects.toMatchObject({ response: { status: 422, data: { code: 'invalid_criterion' } } })
  db.retired.add('cv2')
  renderWithProviders(<CriteriaPage search={{}} change={vi.fn()} />)
  expect(await screen.findByText(/SWE-TST-02, phiên bản 0.1/)).toBeVisible()
  expect(screen.queryByText(/phiên bản 0.2/)).toBeNull()
})
it('preserves an edited draft across concurrent version creation', async () => {
  const user = userEvent.setup()
  renderWithProviders(
    <CriteriaPage search={{ tab: 'personal', personalId: 'pc1' }} change={vi.fn()} />,
  )
  await user.click(await screen.findByText('Tạo phiên bản mới'))
  const title = screen.getByLabelText('Tên tiêu chí')
  await user.clear(title)
  await user.type(title, 'Local')
  await createPersonalCriterionVersion(
    'pc1',
    { ...scenarios.appendVersion.request.body, title: 'Remote', expectedVersionId: 'pcv2' },
    scenarios.appendVersion.request.headers,
  )
  await user.click(screen.getByText('Lưu phiên bản'))
  expect(await screen.findByText(/Bản 3: Remote/)).toBeVisible()
  expect(title).toHaveValue('Local')
  expect(screen.getByText('Lưu phiên bản')).toBeDisabled()
  await user.click(screen.getByText(/Giữ nội dung và dùng bản mới/))
  await user.click(screen.getByText('Lưu phiên bản'))
  expect(await screen.findByText(/Đã lưu bản 4/)).toBeVisible()
  expect(db.personal[0]?.title).toBe('Local')
  expect(db.personal[1]?.title).toBe('Remote')
})
