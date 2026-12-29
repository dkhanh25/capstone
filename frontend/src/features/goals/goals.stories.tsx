import type { Meta, StoryObj } from '@storybook/react-vite'
import { useState } from 'react'
import { expect, userEvent, within } from 'storybook/test'
import { updateGoal } from '@/api/generated/uc01-goals'
import { scenarios } from '../../../../contracts/uc01-goals/fixture.json'
import { GoalsPage } from './index'
import type { Search } from './schemas'

function Demo({ initial = {} }: { initial?: Search }) {
  const [search, change] = useState<Search>(initial)
  return (
    <main>
      <GoalsPage search={search} change={change} />
    </main>
  )
}
const meta = { title: 'Features/Goals', component: Demo } satisfies Meta<typeof Demo>
export default meta
type Story = StoryObj<typeof meta>
export const Normal: Story = {}
export const Empty: Story = { parameters: { mock: { dataset: 'empty' } } }
export const Loading: Story = { parameters: { mock: { delay: 8000 } } }
export const Failure: Story = { parameters: { mock: { failure: '500' } } }
export const PageTwo: Story = { parameters: { mock: { dataset: 'large' } } }
export const Paused: Story = { args: { initial: { state: 'paused' } } }
export const Closed: Story = { args: { initial: { state: 'closed' } } }
export const Create: Story = {
  parameters: { mock: { dataset: 'empty' } },
  play: async ({ canvasElement }) => {
    const canvas = within(canvasElement)
    await userEvent.click(await canvas.findByRole('button', { name: 'Thêm mục tiêu' }))
    const dialog = await within(canvasElement.ownerDocument.body).findByRole('dialog')
    await expect(within(dialog).getByRole('textbox', { name: /Tên mục tiêu/ })).toHaveFocus()
  },
}
export const EditConflict: Story = {
  play: async ({ canvasElement }) => {
    await userEvent.click(
      await within(canvasElement).findByRole('button', { name: 'Chỉnh mục tiêu' }),
    )
    const dialog = within(await within(canvasElement.ownerDocument.body).findByRole('dialog'))
    await userEvent.click(dialog.getByRole('button', { name: 'Chọn tiêu chí' }))
    await userEvent.type(dialog.getByLabelText(/Tên mục tiêu/), ' cho API')
    const { body, headers } = scenarios.updateAvailability.request
    await updateGoal('g1', body, headers)
    await userEvent.click(dialog.getByRole('button', { name: 'Lưu thay đổi' }))
    await expect(await dialog.findByText('Bản mới nhất · 4')).toBeVisible()
  },
}

export const Catalog: Story = {
  play: async ({ canvasElement }) => {
    await userEvent.click(
      await within(canvasElement).findByRole('button', { name: 'Chỉnh mục tiêu' }),
    )
    const dialog = within(await within(canvasElement.ownerDocument.body).findByRole('dialog'))
    await userEvent.click(dialog.getByRole('button', { name: 'Chọn tiêu chí' }))
    await userEvent.click(dialog.getByRole('button', { name: 'Bộ tiêu chí chung' }))
    await expect(
      await dialog.findByRole('button', { name: /^Đổi phiên bản .* phiên bản 0.2$/ }),
    ).toBeVisible()
  },
}
export const RetiredPin: Story = { args: { initial: { state: 'closed' } } }
