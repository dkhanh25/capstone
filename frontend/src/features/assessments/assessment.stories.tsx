import type { Meta, StoryObj } from '@storybook/react-vite'
import { createDb } from '../../../mocks/db/create-db'
import { AssessmentPanel } from './index'

function Demo() {
  const db = createDb()
  const goal = db.goals[0]?.goal
  return goal ? (
    <main className="panel">
      <AssessmentPanel
        goal={goal}
        sources={db.evidence.flatMap((e) => e.items.slice(0, 1))}
        pins={goal.criteria.map((p) => p.criterionVersionId)}
      />
    </main>
  ) : null
}
const meta = { title: 'Features/Assessment', component: Demo } satisfies Meta<typeof Demo>
export default meta
type Story = StoryObj<typeof meta>
export const Partial: Story = {}
export const Insufficient: Story = { parameters: { mock: { outcome: 'insufficient' } } }
export const Historical: Story = { parameters: { mock: { outcome: 'historical' } } }
export const Pending: Story = { parameters: { mock: { outcome: 'pending' } } }
export const Timeout: Story = { parameters: { mock: { outcome: 'timeout' } } }
