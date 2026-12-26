import type { Meta, StoryObj } from '@storybook/react-vite'
import { useState } from 'react'
import { CriteriaPage, criteriaSearch } from './index'

function Demo({ personal = false }: { personal?: boolean }) {
  const [search, change] = useState(() =>
    criteriaSearch.parse({
      goalId: 'g1',
      tab: personal ? 'personal' : 'shared',
      personalId: 'pc1',
    }),
  )
  return (
    <main>
      <CriteriaPage search={search} change={change} />
    </main>
  )
}
const meta = { title: 'Features/Criteria', component: Demo } satisfies Meta<typeof Demo>
export default meta
type Story = StoryObj<typeof meta>
export const Published: Story = {}
export const Personal: Story = { args: { personal: true } }
export const Loading: Story = { parameters: { mock: { delay: 5000 } } }
export const Failure: Story = { parameters: { mock: { failure: '500' } } }
