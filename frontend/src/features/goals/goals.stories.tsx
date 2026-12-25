import type { Meta, StoryObj } from '@storybook/react-vite'
import { useState } from 'react'
import { expect, userEvent, within } from 'storybook/test'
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
    await userEvent.click(await canvas.findByRole('button', { name: 'Tạo mục tiêu' }))
    const dialog = await within(canvasElement.ownerDocument.body).findByRole('dialog')
    await expect(within(dialog).getByRole('textbox', { name: /Tên mục tiêu/ })).toHaveFocus()
  },
}
