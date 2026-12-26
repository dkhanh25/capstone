import { ChevronRight, Target } from 'lucide-react'
import type { Goal, GoalSummary } from '@/api/generated/uc01-goals'
import { GoalDetails } from './goal-details'

const labels = { active: 'Đang thực hiện', paused: 'Tạm dừng', closed: 'Đã đóng' }
export function GoalList({
  items,
  selected,
  select,
  edit,
}: {
  items: GoalSummary[]
  selected: string
  select: (id: string) => void
  edit: (goal: Goal) => void
}) {
  const summary = items.find((item) => item.id === selected)
  return (
    <div className="goals">
      {items.length > 0 && (
        <div className="panel list">
          {items.map((item) => (
            <button
              type="button"
              key={item.id}
              className="rounded-lg aria-pressed:bg-muted"
              aria-pressed={selected === item.id}
              onClick={() => select(item.id)}
            >
              <span className="target">
                <Target size={21} />
              </span>
              <span className="min-w-0">
                <strong>{item.title}</strong>
                <span className="description">
                  {item.id === selected ? 'Đang chọn · ' : ''}
                  {labels[item.state]} · {item.evidenceCount} minh chứng
                </span>
              </span>
              <ChevronRight className="ml-auto shrink-0 text-muted-foreground" size={16} />
            </button>
          ))}
        </div>
      )}
      <GoalDetails key={selected} id={selected} summary={summary} edit={edit} />
    </div>
  )
}
