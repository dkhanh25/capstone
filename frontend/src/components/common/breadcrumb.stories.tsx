import type { Meta, StoryObj } from '@storybook/react-vite'
import { PageHeader } from './index'

const meta = { title: 'Common/Page header', component: PageHeader } satisfies Meta<
  typeof PageHeader
>
export default meta
type Story = StoryObj<typeof meta>
export const Root: Story = { args: { title: 'Kế hoạch' } }
export const Practice: Story = {
  args: { title: 'Ghi kết quả', parent: <a href="/plan?goalId=g1">Kế hoạch</a> },
}
