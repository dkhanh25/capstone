import { Check, ChevronRight, Target } from 'lucide-react'
import { useRef } from 'react'
import type { Goal, GoalSummary } from '@/api/generated/uc01-goals'
import { GoalDetails } from './goal-details'

const labels = { active: 'Đang thực hiện', paused: 'Tạm dừng', closed: 'Đã đóng' }
function focusDetail() {
  const detail = document.getElementById('selected-goal')
  detail?.focus({ preventScroll: true })
  detail?.scrollIntoView({ block: 'start', behavior: 'instant' })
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
  function revealSelection() {
    if (focusTarget.current !== selected) return
    focusTarget.current = undefined
    focusDetail()
  }
  function showGoal(id: string) {
    if (window.innerWidth <= 960) {
      if (id === selected) focusDetail()
      else focusTarget.current = id
    }
    select(id)
  }
  const summary = items.find((item) => item.id === selected)
  return (
    <div className="goals goal-workspace">
      {items.length > 0 && (
        <section
          id="goal-choices"
          aria-label="Danh sách mục tiêu"
          className="panel list goal-choices"
        >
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
                  {item.id === selected
                    ? 'Đang chọn'
                    : item.state === 'active'
                      ? 'Có thể tiếp tục'
                      : labels[item.state]}
                  {item.id === selected && item.state !== 'active'
                    ? ` · ${labels[item.state]}`
                    : ''}{' '}
                  · {item.evidenceCount} minh chứng
                </span>
              </span>
              <ChevronRight
                aria-hidden
                className="ml-auto shrink-0 text-muted-foreground"
                size={16}
              />
            </button>
          ))}
        </section>
      )}
      <GoalDetails
        onReady={revealSelection}
        key={selected}
        id={selected}
        summary={summary}
        edit={edit}
      />
    </div>
  )
}
