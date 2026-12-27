import { useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { useEffect, useState } from 'react'
import { z } from 'zod'
import { useGetGoal } from '@/api/generated/uc01-goals'
import { getListGoalActionsQueryKey } from '@/api/generated/uc05-actions'
import { env } from '@/app/config'
import { PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { GoalSwitcher } from '@/features/goals'
import { Draft, usePlan } from '@/features/planning'
import { useWorkspace } from '@/stores'
import { ActionCard, states } from './action-card'
import { SuggestionFeedback } from './suggestion-feedback'

export const planSearch = z.object({
  goalId: z
    .string()
    .regex(/^[a-zA-Z0-9_-]+$/)
    .optional()
    .catch(undefined),
})
export function PlanPage({ goalId }: { goalId?: string }) {
  return (
    <>
      <PageHeader title="Kế hoạch" />
      {goalId ? (
        <Plan goalId={goalId} />
      ) : (
        <div className="panel">
          <a className="underline" href="/goals">
            Chọn mục tiêu để xem kế hoạch
          </a>
        </div>
      )}
    </>
  )
}

function Plan({ goalId }: { goalId: string }) {
  const client = useQueryClient()
  const goal = useGetGoal(goalId)
  const plan = usePlan(goalId, goal.isSuccess)
  const [base, setBase] = useState<string | null>()
  const [filter, setFilter] = useState('')
  const [message, setMessage] = useState('')
  const choose = useWorkspace((s) => s.select)
  useEffect(() => {
    if (goal.data) choose(goalId)
  }, [goalId, goal.data, choose])
  if (
    goal.isError ||
    (plan.isError && !plan.data) ||
    (isAxiosError(plan.error) && [401, 403, 404].includes(plan.error.response?.status ?? 0))
  )
    return <ErrorState retry={() => void (goal.isError ? goal : plan).refetch()} />
  if (!goal.data || !plan.data) return <LoadingState />
  const rows = plan.data.items.filter((a) => !filter || a.state === filter)
  async function refresh() {
    await client.invalidateQueries({ queryKey: getListGoalActionsQueryKey(goalId) })
  }
  return (
    <div className="grid min-w-0 gap-4 [overflow-wrap:anywhere]">
      <div className="flex flex-wrap items-center gap-3">
        <h2 className="mr-auto">{goal.data.title}</h2>
        <GoalSwitcher goalId={goalId} path="/plan" />
        {env.VITE_ENABLE_REMINDERS === 'true' && (
          <a className="underline" href={`/schedule?goalId=${goalId}`}>
            Lịch rà soát
          </a>
        )}
        {env.VITE_ENABLE_REVIEWS === 'true' && (
          <a className="underline" href={`/history?goalId=${goalId}`}>
            Tổng kết và lịch sử
          </a>
        )}
        <a className="hidden underline md:inline" href={`/goals?goalId=${goalId}`}>
          Mục tiêu
        </a>
        <a className="hidden underline md:inline" href={`/evidence?goalId=${goalId}`}>
          Minh chứng
        </a>
      </div>
      <div className="flex flex-wrap items-center justify-between gap-2">
        <select
          aria-label="Lọc trạng thái bước"
          className="filter"
          value={filter}
          onChange={(e) => setFilter(e.target.value)}
        >
          <option value="">Tất cả bước ({plan.data.items.length})</option>
          {Object.entries(states).map(([k, v]) => (
            <option key={k} value={k}>
              {v}
            </option>
          ))}
        </select>
        <Button
          disabled={base !== undefined}
          onClick={() => {
            setBase(plan.data.planRevisionId)
            setMessage('')
          }}
        >
          Thêm bước thủ công
        </Button>
      </div>
      {message && <p role="status">{message}</p>}
      {['mock', 'mapping-test'].includes(import.meta.env.MODE) && goalId === 'g1' && (
        <details className="panel">
          <summary className="cursor-pointer font-semibold">
            Gợi ý mẫu · Kiểm tra giá trị ngay ngoài biên
          </summary>
          <p className="my-3">
            Thử thêm đầu vào 6 khi hàm chỉ nhận số từ 1 đến 5. Đây là ví dụ để thử phản hồi, không
            làm thay đổi kế hoạch.
          </p>
          <SuggestionFeedback id="s1" version="sv1" />
        </details>
      )}
      {base !== undefined && (
        <Draft
          manualRoute
          initial={{ base }}
          latest={plan.data.planRevisionId}
          refresh={refresh}
          goalId={goalId}
          close={(task) => {
            setBase(undefined)
            if (task) {
              setFilter('')
              setMessage(`Đã thêm bước · ${task}`)
            }
          }}
        />
      )}
      {!rows.length && base === undefined && (
        <p className="panel">
          {filter
            ? 'Không có bước phù hợp.'
            : 'Kế hoạch chưa có bước nào. Chọn “Thêm bước thủ công” và ghi một việc bạn có thể hoàn thành trong buổi luyện tiếp theo.'}
        </p>
      )}
      {rows.map((action) => (
        <ActionCard key={action.id} action={action} goalId={goalId} refresh={refresh} />
      ))}
    </div>
  )
}
