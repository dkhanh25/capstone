import { useEffect, useState } from 'react'
import { z } from 'zod'
import { useGetGoal } from '@/api/generated/uc01-goals'
import { env } from '@/app/config'
import { PageHeader } from '@/components/common'
import { Button } from '@/components/ui'
import { useWorkspace } from '@/stores'
import { Catalog } from './catalog'
import { Personal } from './personal'

const id = z
  .string()
  .regex(/^[A-Za-z0-9_-]+$/)
  .optional()
  .catch(undefined)
export const criteriaSearch = z.object({
  goalId: id,
  personalId: id,
  tab: z.enum(['personal', 'shared']).optional().catch(undefined),
})
type Search = z.infer<typeof criteriaSearch>
export function CriteriaPage({ search, change }: { search: Search; change: (s: Search) => void }) {
  const personal = env.VITE_ENABLE_PERSONAL_CRITERIA === 'true'
  const active = personal && search.tab === 'personal'
  const goal = useGetGoal(search.goalId ?? '', {
    query: { enabled: !!search.goalId, structuralSharing: false },
  })
  const select = useWorkspace((s) => s.select)
  const [editing, setEditing] = useState(false)
  useEffect(() => {
    if (!active) setEditing(false)
  }, [active])
  useEffect(() => {
    if (goal.data) select(goal.data.id)
  }, [goal.data, select])
  const target = goal.isSuccess ? goal.data : undefined
  return (
    <>
      <PageHeader title="Bộ tiêu chí" />
      <div className="grid min-w-0 gap-4 [overflow-wrap:anywhere]">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            {target ? (
              <>
                <span className="description">Mục tiêu đang chọn</span>
                <h2>{target.title}</h2>
              </>
            ) : search.goalId ? (
              <p>{goal.isError ? 'Mục tiêu không khả dụng.' : 'Đang tải mục tiêu…'}</p>
            ) : (
              <p>Mở từ một mục tiêu để gắn phiên bản cụ thể.</p>
            )}
          </div>
          <a href="/goals" className="underline">
            Chọn mục tiêu
          </a>
        </div>
        {personal && (
          <div className="flex flex-wrap gap-2">
            <Button
              disabled={editing}
              aria-pressed={!active}
              variant={active ? 'outline' : 'default'}
              onClick={() => change({ ...search, tab: 'shared' })}
            >
              Bộ chung
            </Button>
            <Button
              aria-pressed={active}
              variant={active ? 'default' : 'outline'}
              onClick={() => change({ ...search, tab: 'personal' })}
            >
              Của tôi
            </Button>
          </div>
        )}
        {active ? (
          <Personal
            id={search.personalId}
            goal={target}
            editing={editing}
            setEditing={setEditing}
            open={(personalId) => change({ ...search, personalId })}
          />
        ) : (
          <Catalog goal={target} />
        )}
      </div>
    </>
  )
}
