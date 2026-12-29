import type { Meta, StoryObj } from '@storybook/react-vite'
import { PlanPage } from './index'

const meta = {
  title: 'Features/Actions',
  component: PlanPage,
  args: { goalId: 'g1' },
} satisfies Meta<typeof PlanPage>
export default meta
type Story = StoryObj<typeof meta>
export const Normal: Story = {}
export const Practice: Story = { args: { record: 'a3' } }
export const Empty: Story = { args: { goalId: 'g2' } }
export const Unavailable: Story = { parameters: { mock: { session: 'other' } } }
