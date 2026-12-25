import { ChevronRight, Target } from 'lucide-react'
import type { GoalSummary } from '@/api/generated/uc01-goals'
import { formatDate } from '@/lib/date'

const labels = { active: 'Có thể tiếp tục', paused: 'Tạm dừng', closed: 'Đã đóng' }
export function GoalList({
  items,
  selected,
  select,
}: {
  items: GoalSummary[]
  selected: GoalSummary
  select: (id: string) => void
}) {
  return (
    <div className="goals">
      <div className="panel list">
        {items.map((item) => (
          <button
            type="button"
            key={item.id}
            aria-pressed={selected.id === item.id}
            onClick={() => select(item.id)}
          >
            <span className="target">
              <Target size={21} />
            </span>
            <span className="min-w-0">
              <strong>{item.title}</strong>
              <span className="description">
                {item.id === selected.id ? 'Đang chọn · ' : ''}
                {labels[item.state]} · {item.evidenceCount} minh chứng
              </span>
            </span>
            <ChevronRight className="ml-auto shrink-0 text-muted-foreground" size={16} />
          </button>
        ))}
      </div>
      <section className="panel details" aria-live="polite">
        <h2>{selected.title}</h2>
        <p>
          Thời gian mỗi lần làm việc ·{' '}
          {selected.minutesPerSession ? `${selected.minutesPerSession} phút` : 'Chưa xác định'}
        </p>
        <p className="text-muted-foreground">Cập nhật {formatDate(selected.updatedAt)}</p>
      </section>
    </div>
  )
}
