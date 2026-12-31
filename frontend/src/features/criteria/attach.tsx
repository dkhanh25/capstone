import { useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { responseHeaders } from '@/api'
import {
  type Goal,
  type GoalCriterionRole,
  getGetGoalQueryKey,
  getListGoalsQueryKey,
  useUpdateGoal,
} from '@/api/generated/uc01-goals'
import { Button } from '@/components/ui'
export function Attach({
  goal,
  scope,
  id,
  version,
  label,
  onAttached,
}: {
  goal?: Goal
  scope: 'shared' | 'personal'
  id: string
  version: string
  label: string
  onAttached?: (version: string) => void
}) {
  const [role, setRole] = useState<GoalCriterionRole>()
  const [baseline, setBaseline] = useState<string>()
  const client = useQueryClient()
  const save = useUpdateGoal()
  if (!goal) return null
  const prior = goal.criteria.find((c) => c.scope === scope && c.criterionId === id)
  const tag = responseHeaders(goal)?.etag
  const selected = prior?.criterionVersionId === version
  const unchanged = selected && role === prior.role
  const stale = save.error?.response?.status === 412 || baseline !== tag
  function submit(current: Goal, choice: GoalCriterionRole) {
    if (stale || !tag || unchanged || save.isPending) return
    const criteria = current.criteria
      .filter((c) => c !== prior)
      .map(({ criterionVersionId, role }) => ({ criterionVersionId, role }))
    criteria.push({ criterionVersionId: version, role: choice })
    save.mutate(
      { id: current.id, data: { criteria }, headers: { 'If-Match': tag } },
      {
        onSuccess: async (updated) => {
          const key = getGetGoalQueryKey(current.id)
          await client.cancelQueries({ queryKey: key })
          client.setQueryData(key, updated)
          void client.invalidateQueries({ queryKey: getListGoalsQueryKey() })
          setRole(undefined)
          onAttached?.(version)
        },
      },
    )
  }
  return (
    <div className="grid gap-3 border-t pt-4">
      {selected && (
        <strong role="status">
          Đã gắn vào mục tiêu ({prior.role === 'target' ? 'tiêu chí chính' : 'khám phá'})
        </strong>
      )}
      {!role ? (
        <Button
          variant="outline"
          className="justify-self-start"
          onClick={() => {
            save.reset()
            setBaseline(tag)
            setRole(prior?.role ?? 'target')
          }}
        >
          {selected ? 'Đổi vai trò' : 'Gắn vào mục tiêu'}
        </Button>
      ) : (
        <>
          <p>
            {prior && !selected
              ? `Thay bản ${prior.versionLabel} bằng bản ${label} trong`
              : `Gắn phiên bản ${label} vào`}{' '}
            “{goal.title}”.
          </p>
          <label className="grid justify-items-start gap-2 font-medium">
            Vai trò
            <select
              className="filter"
              value={role}
              onChange={(e) => setRole(e.target.value === 'target' ? 'target' : 'exploration')}
            >
              <option value="target">Tiêu chí chính</option>
              <option value="exploration">Khám phá</option>
            </select>
          </label>
          {stale ? (
            <>
              <p role="alert">Mục tiêu đã thay đổi. Tải lại trước khi xác nhận.</p>
              <Button
                variant="outline"
                onClick={async () => {
                  const key = getGetGoalQueryKey(goal.id)
                  await client.invalidateQueries({ queryKey: key })
                  const latest = client.getQueryData(key)
                  if (latest) setBaseline(responseHeaders(latest)?.etag)
                  save.reset()
                }}
              >
                Tải lại mục tiêu
              </Button>
            </>
          ) : (
            save.isError && (
              <p role="alert">Không thể gắn phiên bản này. Kiểm tra lại quyền và phiên bản.</p>
            )
          )}
          <div className="flex flex-wrap gap-2">
            <Button
              disabled={!tag || save.isPending || stale || unchanged}
              onClick={() => submit(goal, role)}
            >
              Gắn tiêu chí
            </Button>
            <Button variant="outline" disabled={save.isPending} onClick={() => setRole(undefined)}>
              Hủy
            </Button>
          </div>
        </>
      )}
    </div>
  )
}
