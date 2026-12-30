import type { Meta, StoryObj } from '@storybook/react-vite'
import { useState } from 'react'
import { createDb } from '../../../mocks/db/create-db'
import { MappingPanel, type Step } from './index'

function Demo() {
  const [open, setOpen] = useState(true)
  const [db] = useState(() => createDb())
  const [step, change] = useState<Step>('sources')
  const [sources, setSources] = useState(() =>
    db.evidence.flatMap((e) => e.items.slice(0, 1).map((r) => ({ ...r, evidenceId: e.id }))),
  )
  const goal = db.goals[0]?.goal
  return goal ? (
    <main>
      {!open ? (
        <button type="button" onClick={() => setOpen(true)}>
          Chọn phiên bản
        </button>
      ) : (
        <MappingPanel
          updateSources={setSources}
          close={() => {
            change('sources')
            setOpen(false)
          }}
          step={step}
          change={change}
          goal={goal}
          sources={sources}
          remove={(id) => setSources((s) => s.filter((r) => r.revisionId !== id))}
        />
      )}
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
