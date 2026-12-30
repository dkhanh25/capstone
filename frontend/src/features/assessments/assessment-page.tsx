import { ScanLine } from 'lucide-react'
import { useEffect } from 'react'
import { useGetGoal } from '@/api/generated/uc01-goals'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { useWorkspace } from '@/stores'
import { History } from './history'
import { MappingResult, type MappingTarget } from './mapping-result'
import './findings.css'

type Props = {
  mapping?: MappingTarget
  goalId?: string
  assessmentId?: string
  evidenceRevisionId?: string
  criterionVersionId?: string
}
export function AssessmentPage({
  mapping,
  evidenceRevisionId,
  goalId,
  assessmentId,
  criterionVersionId,
}: Props) {
  const goal = useGetGoal(goalId ?? '', { query: { enabled: !!goalId } })
  const select = useWorkspace((s) => s.select)
  useEffect(() => {
    select(goal.data?.id)
  }, [select, goal.data?.id])
  return (
    <div className="findings grid min-w-0 gap-4 md:gap-6">
      <div className="order-[-2] flex flex-wrap items-center justify-between gap-2">
        <h1>Nhận định</h1>
        {goalId && (
          <Button asChild variant="outline" className="max-md:text-xs">
            <a href={`/evidence?goalId=${encodeURIComponent(goalId)}`}>
              <ScanLine />
              Chọn minh chứng
            </a>
          </Button>
        )}
      </div>
      {!goalId ? (
        <div className="panel">
          <a className="underline" href="/goals">
            Chọn mục tiêu để xem nhận định
          </a>
        </div>
      ) : goal.isError ? (
        <ErrorState
          expired={goal.error.response?.status === 401}
          retry={() => void goal.refetch()}
        />
      ) : goal.isPending ? (
        <LoadingState />
      ) : mapping ? (
        <MappingResult key={mapping.runId} goal={goal.data} target={mapping} />
      ) : (
        <History
          key={JSON.stringify([goalId, assessmentId, criterionVersionId, evidenceRevisionId])}
          standalone
          goal={goal.data}
          target={assessmentId}
          evidenceRevisionId={evidenceRevisionId}
          criterionVersionId={criterionVersionId}
        />
      )}
    </div>
  )
}
