import type { Meta, StoryObj } from '@storybook/react-vite'
import { useState } from 'react'
import { DurationDial } from './dial'

function Demo({ initial = 15 }: { initial?: number }) {
  const [minutes, change] = useState<number | null>(initial)
  return (
    <div className="grid w-full max-w-[465px] gap-4">
      <DurationDial minutes={minutes} change={change} />
    </div>
  )
}
const meta = { title: 'Features/Practice/Duration', component: Demo } satisfies Meta<typeof Demo>
export default meta
type Story = StoryObj<typeof meta>
export const Default: Story = {}
export const Minimum: Story = { args: { initial: 5 } }
export const Maximum: Story = { args: { initial: 60 } }
export const Custom: Story = { args: { initial: 25 } }
