import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, it, vi } from 'vitest'
import {
  createEvidence,
  listEvidence,
  listEvidenceRevisions,
  updateEvidence,
} from '@/api/generated/uc02-evidence'
import { renderWithProviders } from '@/test/render'
import { scenarios, setup } from '../../../../contracts/uc02-evidence/fixture.json'
import { db } from '../../../mocks/node'
import { EvidencePage } from './index'

async function open(name: string) {
  const user = userEvent.setup()
  renderWithProviders(<EvidencePage search={{ goalId: 'g1' }} change={vi.fn()} />)
  if (name === 'Chỉnh sửa') await user.click(await screen.findByRole('button', { name: /v8/ }))
  await user.click(await screen.findByRole('button', { name }))
  const dialog = within(screen.getByRole('dialog'))
  return {
    user,
    dialog,
    save: dialog.getByRole('button', { name: 'Lưu minh chứng' }),
    text: dialog.getByLabelText('Nội dung hoặc đoạn trích'),
  }
}
it('validates Unicode length and provenance without truncation, saves an attributed opinion', async () => {
  const { user, dialog, save, text } = await open('Thêm minh chứng')
  await user.selectOptions(dialog.getByLabelText('Loại nguồn'), 'reported_opinion')
  await user.type(dialog.getByLabelText('Tên minh chứng'), 'Nhận xét')
  await user.click(text)
  await user.paste('🙂'.repeat(20001))
  const url = dialog.getByLabelText('Liên kết tham khảo')
  await user.type(url, 'http://test')
  await user.click(save)
  await waitFor(() => expect(text).toHaveFocus())
  expect(text).toHaveValue('🙂'.repeat(20001))
  expect(url).toHaveAccessibleDescription(/HTTPS/)
  await user.clear(url)
  await user.clear(text)
  await user.paste('  Ý kiến\n🙂  ')
  await user.click(save)
  expect(await screen.findByRole('heading', { name: /Nhận xét/ })).toBeVisible()
  expect(db.evidence[0]?.items[0]).toMatchObject({
    text: '  Ý kiến\n🙂  ',
    sourceRef: null,
    contribution: null,
    observedAt: null,
  })
  expect(screen.getByText(/chưa xác minh với người nhận xét/)).toBeVisible()
  expect(db.runs.size).toBe(0)
})
it('merges changes only after comparison and keeps the original version', async () => {
  const { user, dialog, save, text } = await open('Chỉnh sửa')
  expect(dialog.getByLabelText('Loại nguồn')).toBeDisabled()
  await user.clear(text)
  await user.type(text, 'Local')
  await updateEvidence('e1', { title: 'Remote' }, { 'If-Match': setup.evidence.etag })
  await user.click(save)
  expect(await dialog.findByText('Remote')).toBeVisible()
  expect(text).toHaveValue('Local')
  expect(save).toBeDisabled()
  await user.click(dialog.getByRole('button', { name: 'Giữ phần tôi đã sửa' }))
  await user.click(save)
  await user.click(await screen.findByRole('button', { name: 'Chọn phiên bản' }))
  expect(await screen.findByRole('radio', { name: /Remote.*v10/ })).toBeChecked()
  const history = await listEvidenceRevisions('e1')
  expect(history.items[0]).toMatchObject({ title: 'Remote', text: 'Local', revisionNo: 10 })
  expect(history.items[2]).toEqual(setup.evidence.current)
  expect((await listEvidence('g1', { inUse: true })).items).toEqual([])
})
it('replays creates, rejects a changed key and isolates goals and owners', async () => {
  const body = { ...scenarios.create.request.body, sourceKind: 'practice' as const }
  const headers = { 'Idempotency-Key': 'demo' }
  const first = await createEvidence('g2', body, headers)
  expect(await createEvidence('g2', body, headers)).toEqual(first)
  await expect(createEvidence('g1', body, headers)).rejects.toMatchObject({
    response: { status: 409 },
  })
  expect((await listEvidence('g2')).items).toHaveLength(1)
  expect((await listEvidence('g1')).items[0]).not.toHaveProperty('text')
  db.settings.session = 'other'
  await expect(listEvidenceRevisions(first.id)).rejects.toMatchObject({ response: { status: 404 } })
  await expect(createEvidence('g2', body, headers)).rejects.toMatchObject({
    response: { status: 404 },
  })
})

it('resets pagination when switching evidence filters', async () => {
  const change = vi.fn()
  const user = userEvent.setup()
  renderWithProviders(<EvidencePage search={{ goalId: 'g1', cursor: 'next' }} change={change} />)
  await user.click(await screen.findByRole('button', { name: 'Đang dùng' }))
  expect(change).toHaveBeenLastCalledWith({ goalId: 'g1', inUse: true })
  await user.click(screen.getByRole('button', { name: 'Tự phản ánh' }))
  expect(change).toHaveBeenLastCalledWith({ goalId: 'g1', sourceKind: 'reflection' })
  await user.click(screen.getByRole('button', { name: 'Tất cả' }))
  expect(change).toHaveBeenLastCalledWith({ goalId: 'g1' })
})
