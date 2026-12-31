import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import type { Goal } from '@/api/generated/uc01-goals'
import { Button } from '@/components/ui'
import { checkSelection, conditionsFor, Review } from '@/features/mapping'
import { AssessmentPanel } from './assessment-panel'
import { SourceCard } from './source-card'
import { useSources } from './use-sources'

export type MappingTarget = { runId: string; revision: string; sources: string[]; pins: string[] }

export function MappingResult({ goal, target }: { goal: Goal; target: MappingTarget }) {
  const client = useQueryClient()
  const query = useSources(goal.id, target.sources)
  const [warning, warn] = useState('')
  const criteria = goal.criteria.filter((c) => target.pins.includes(c.criterionVersionId))
  const conditions = useQuery({
    queryKey: ['mapping-conditions', goal.id, goal.revisionId, target.pins],
    queryFn: async () => (await Promise.all(criteria.map(conditionsFor))).flat(),
  })
  if (query.isError || conditions.isError)
    return (
      <Button
        onClick={() => {
          void query.refetch()
          void conditions.refetch()
        }}
      >
        Tải lại dữ liệu đối chiếu
      </Button>
    )
  if (query.isPending || conditions.isPending) return <p role="status">Đang tải đề xuất…</p>
  const sources = Object.values(query.data)
  if (sources.length !== target.sources.length || criteria.length !== target.pins.length)
    return <p role="alert">Minh chứng hoặc tiêu chí không còn khả dụng.</p>
  const scope = {
    id: target.runId,
    goalRevisionId: target.revision,
    sources,
    conditions: conditions.data,
  }
  async function validate() {
    const issue = await checkSelection(
      client,
      goal,
      sources.map((s) => ({ ...s, evidenceId: s.evidenceId ?? '' })),
      () => {},
    )
    warn(issue?.message ?? '')
    return issue?.message
  }
  return (
    <div className="grid min-w-0 items-start gap-5 lg:grid-cols-[1.12fr_1fr]">
      <div className="grid min-w-0 gap-4">
        {sources.map((s) => (
          <SourceCard key={s.revisionId} source={s} citations={[]} />
        ))}
      </div>
      <section className="panel grid min-w-0 gap-[18px] text-[13px]">
        {criteria.map((c) => (
          <h2 key={c.criterionVersionId}>{c.title}</h2>
        ))}
        <Review scope={scope}>
          {warning && <p role="alert">{warning}</p>}
          {goal.revisionId === target.revision && (
            <AssessmentPanel
              goal={goal}
              sources={sources}
              pins={target.pins}
              mappingId={scope.id}
              validate={validate}
            />
          )}
        </Review>
      </section>
    </div>
  )
}
