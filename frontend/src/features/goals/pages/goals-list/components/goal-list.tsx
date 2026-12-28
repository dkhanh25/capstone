import { Check, ChevronRight, Target } from 'lucide-react'
import { useLayoutEffect, useRef } from 'react'
import type { Goal, GoalSummary } from '@/api/generated/uc01-goals'
import { GoalDetails } from './goal-details'

const labels = { active: 'Đang thực hiện', paused: 'Tạm dừng', closed: 'Đã đóng' }
function focusDetail() {
  const detail = document.getElementById('selected-goal')
  detail?.focus({ preventScroll: true })
  detail?.scrollIntoView({ block: 'start' })
}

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
  const focusTarget = useRef<string | undefined>(undefined)
  useLayoutEffect(() => {
    if (focusTarget.current === selected) {
      focusTarget.current = undefined
      focusDetail()
    }
  }, [selected])
  function showGoal(id: string) {
    if (window.innerWidth <= 960) {
      if (id === selected) focusDetail()
      else focusTarget.current = id
    }
    select(id)
  }
  const summary = items.find((item) => item.id === selected)
  return (
    <div className="goals">
      {items.length > 0 && (
        <div className="panel list goal-choices">
          {items.map((item) => (
            <button
              type="button"
              key={item.id}
              className="rounded-lg aria-pressed:bg-muted"
              aria-pressed={selected === item.id}
              onClick={() => showGoal(item.id)}
            >
              <span className="target">
                {selected === item.id ? (
                  <Check aria-hidden size={19} strokeWidth={2.6} />
                ) : (
                  <Target aria-hidden size={20} />
                )}
              </span>
              <span className="min-w-0">
                <strong>{item.title}</strong>
                <span className="description">
                  {item.id === selected ? 'Đang chọn · ' : ''}
                  {labels[item.state]} · {item.evidenceCount} minh chứng
                </span>
              </span>
              <ChevronRight
                aria-hidden
                className="ml-auto shrink-0 text-muted-foreground"
                size={16}
              />
            </button>
          ))}
        </div>
      )}
      <GoalDetails key={selected} id={selected} summary={summary} edit={edit} />
    </div>
  )
}
