import type { Meta, StoryObj } from '@storybook/react-vite'
import { useState } from 'react'
import { EvidencePage } from './index'
import type { Search } from './model'

function Demo({ goalId = 'g1' }: { goalId?: string }) {
  const [search, change] = useState<Search>({ goalId })
  return (
    <main>
      <EvidencePage search={search} change={change} />
    </main>
  )
}
const meta = { title: 'Features/Evidence', component: Demo } satisfies Meta<typeof Demo>
export default meta
type Story = StoryObj<typeof meta>
export const Normal: Story = {}
export const Empty: Story = { args: { goalId: 'g2' } }
export const Failure: Story = { parameters: { mock: { failure: '500' } } }
export const Loading: Story = { parameters: { mock: { delay: 5000 } } }
