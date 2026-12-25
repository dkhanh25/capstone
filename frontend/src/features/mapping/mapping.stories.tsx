import type { Meta, StoryObj } from '@storybook/react-vite'
import { useState } from 'react'
import { createDb } from '../../../mocks/db/create-db'
import { MappingPanel } from './index'

function Demo() {
  const [db] = useState(() => createDb())
  const [sources, setSources] = useState(() => db.evidence.flatMap((e) => e.items.slice(0, 1)))
  const goal = db.goals[0]?.goal
  return goal ? (
    <main>
      <MappingPanel
        goal={goal}
        sources={sources}
        remove={(id) => setSources((s) => s.filter((r) => r.revisionId !== id))}
      />
    </main>
  ) : null
}
const meta = { title: 'Features/Mapping', component: Demo } satisfies Meta<typeof Demo>
export default meta
type Story = StoryObj<typeof meta>
export const Review: Story = {}
export const NoMatch: Story = { parameters: { mock: { outcome: 'insufficient' } } }
export const Historical: Story = { parameters: { mock: { outcome: 'historical' } } }
export const Pending: Story = { parameters: { mock: { outcome: 'pending' } } }
export const InvalidOutput: Story = { parameters: { mock: { outcome: 'invalidOutput' } } }
