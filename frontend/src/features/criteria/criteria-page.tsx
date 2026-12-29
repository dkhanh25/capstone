import { Link } from '@tanstack/react-router'
import { useEffect, useState } from 'react'
import { z } from 'zod'
import { useGetGoal } from '@/api/generated/uc01-goals'
import { env } from '@/app/config'
import { PageHeader } from '@/components/common'
import { Button } from '@/components/ui'
import { useWorkspace } from '@/stores'
import { Catalog } from './catalog'
import { CriterionSummary } from './criterion-summary'
import { Personal } from './personal'

const id = z
  .string()
  .regex(/^[A-Za-z0-9_-]+$/)
  .optional()
  .catch(undefined)
export const criteriaSearch = z.object({
  goalId: id,
  assessmentId: z.string().min(1).optional().catch(undefined),
  criterionVersionId: z.string().optional().catch(undefined),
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
  if (search.criterionVersionId && search.assessmentId && search.goalId && !active)
    return (
      <>
        <PageHeader title="Bộ tiêu chí" />
        <CriterionSummary
          goalId={search.goalId}
          assessmentId={search.assessmentId}
          version={search.criterionVersionId}
          create={
            personal
              ? () => {
                  change({ ...search, tab: 'personal', assessmentId: undefined })
                  setEditing(true)
                }
              : undefined
          }
          browse={() => change({ ...search, assessmentId: undefined })}
        />
      </>
    )
  return (
    <>
      <PageHeader title="Bộ tiêu chí" />
      <div className="grid min-w-0 gap-4 [overflow-wrap:anywhere]">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            {target ? (
              <p>
                Đang gắn cho mục tiêu <strong>{target.title}</strong>
              </p>
            ) : search.goalId ? (
              <p>{goal.isError ? 'Mục tiêu không khả dụng.' : 'Đang tải mục tiêu…'}</p>
            ) : (
              <p>Chọn một mục tiêu nếu bạn muốn gắn tiêu chí vào đó.</p>
            )}
          </div>
          <div className="flex flex-wrap items-center gap-3">
            <Link to="/goals" className="underline">
              {target ? 'Đổi mục tiêu' : 'Chọn mục tiêu'}
            </Link>
            {target?.criteria.some((c) => c.role === 'target' && c.title) && (
              <Button asChild>
                <Link to="/evidence" search={{ goalId: target.id }}>
                  Chọn minh chứng
                </Link>
              </Button>
            )}
          </div>
        </div>
        {personal && (
          <div className="segments">
            <button
              type="button"
              disabled={editing}
              aria-pressed={!active}
              onClick={() => change({ ...search, tab: 'shared' })}
            >
              Bộ chung
            </button>
            <button
              type="button"
              aria-pressed={active}
              onClick={() => change({ ...search, tab: 'personal' })}
            >
              Của tôi
            </button>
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
          <Catalog
            key={search.criterionVersionId}
            initialVersion={search.criterionVersionId}
            goal={target}
          />
        )}
      </div>
    </>
  )
}
