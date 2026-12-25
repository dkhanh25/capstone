import type { Meta, StoryObj } from '@storybook/react-vite'
import { Planning } from './index'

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
