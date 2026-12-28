import type { Meta, StoryObj } from '@storybook/react-vite'
import { TodayPage } from './today-page'

export default { title: 'Features/Today', component: TodayPage } satisfies Meta<typeof TodayPage>
type Story = StoryObj<typeof TodayPage>
export const Active: Story = { args: { goalId: 'g1' } }
export const Empty: Story = { parameters: { mock: { dataset: 'empty' } } }
export const Paused: Story = { args: { goalId: 'g4' } }
export const Loading: Story = { parameters: { mock: { delay: 5000 } } }
