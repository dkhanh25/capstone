import { SchedulePage } from './schedule-page'
import { ThisWeek } from './this-week'
export default { title: 'Features/Review schedule', component: SchedulePage }
export const Setup = { args: { goalId: 'g1' } }
export const PausedGoal = { args: { goalId: 'g4' } }
export const NoSelection = {}

export const SidebarWeek = {
  render: () => (
    <div className="w-[236px] bg-[var(--sidebar-surface)] px-4 py-6">
      <ThisWeek goalId="g1" />
    </div>
  ),
}
