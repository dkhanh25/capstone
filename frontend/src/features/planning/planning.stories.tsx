import type { Meta, StoryObj } from '@storybook/react-vite'
import { Planning } from './index'
import { SuggestionProgress } from './next-step'

const meta = {
  title: 'Features/Planning',
  component: Planning,
  args: { goalId: 'g1' },
} satisfies Meta<typeof Planning>
export default meta
type Story = StoryObj<typeof meta>
export const Manual: Story = {}
export const Empty: Story = { args: { goalId: 'g2' } }
export const Unavailable: Story = { parameters: { mock: { session: 'other' } } }
export const WaitingForSuggestion: Story = {
  render: () => (
    <div className="panel grid max-w-md gap-2">
      <SuggestionProgress />
    </div>
  ),
}
