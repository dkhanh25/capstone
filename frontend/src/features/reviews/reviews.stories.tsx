import type { Meta, StoryObj } from '@storybook/react-vite'
import { ReviewPage } from './index'

const meta = {
  title: 'Features/Reviews',
  component: ReviewPage,
  args: { goalId: 'g1' },
} satisfies Meta<typeof ReviewPage>
export default meta
type Story = StoryObj<typeof meta>
export const Normal: Story = {}
export const Empty: Story = { args: { goalId: 'g2' } }
export const Unavailable: Story = { parameters: { mock: { session: 'other' } } }
