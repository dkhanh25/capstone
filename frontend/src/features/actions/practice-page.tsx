import { Link, useNavigate } from '@tanstack/react-router'
import { ArrowRight, ChevronDown, Clock, Pencil } from 'lucide-react'
import { Dialog } from 'radix-ui'
import { useState } from 'react'
import type { Goal } from '@/api/generated/uc01-goals'
import type { Action } from '@/api/generated/uc05-actions'
import { env } from '@/app/config'
import { PageHeader } from '@/components/common'
import { Button } from '@/components/ui'
import { ModalBody, ModalContent } from '@/components/ui/modal'
import { useSources } from '@/features/assessments/use-sources'
import { canPractice, Editor } from './action-card'

type PracticeProps = {
  goalId: string
  goalState: Goal['state']
  action?: Action
  count: number
  number: number
  intent?: 'complete' | 'result'
  refresh: () => Promise<void>
}
export function PracticePage({
  goalId,
  goalState,
  action,
  count,
  number,
  intent,
  refresh,
}: PracticeProps) {
  const navigate = useNavigate()
  const [dialog, show] = useState<'edit' | 'block' | 'skip'>()
  const [notice, announce] = useState('')
  const parent = (
    <Link to="/plan" search={{ goalId, stepId: action?.id }}>
      Kế hoạch
    </Link>
  )
  if (!action || goalState !== 'active' || !canPractice(action))
    return (
      <>
        <PageHeader title="Ghi kết quả" parent={parent} />
        <div className="panel">
          <p role="status">
            {!action
              ? 'Bước này không còn trong kế hoạch.'
              : 'Trạng thái hiện tại chưa cho phép ghi kết quả.'}
          </p>
        </div>
      </>
    )
  const step = action.step
  const props = { goalId, action, refresh }
  const block = action.state === 'in_progress'
  const close = (message: string) => {
    if (!message || dialog === 'edit') {
      show(undefined)
      announce(message)
      return
    }
    void navigate({ to: '/plan', search: { goalId, stepId: action.id }, replace: true })
  }
  return (
    <div className="min-w-0 [overflow-wrap:anywhere]">
      <PageHeader title="Ghi kết quả" parent={parent}>
        {step.estimatedMinutes && (
          <Button
            variant="outline"
            className="min-h-10"
            aria-label={`Chỉnh thời lượng, ${step.estimatedMinutes} phút`}
            onClick={() => show('edit')}
          >
            <Clock />
            {step.estimatedMinutes} phút
            <ChevronDown />
          </Button>
        )}
      </PageHeader>
      {(block || action.state === 'planned') && (
        <Button
          variant="outline"
          className="mb-6 min-h-11 w-full sm:max-w-[330px]"
          onClick={() => show(block ? 'block' : 'skip')}
        >
          {block ? 'Gặp trở ngại' : 'Bỏ qua bước này'}
        </Button>
      )}
      {notice && (
        <p role="status" className="mb-4">
          {notice}
        </p>
      )}
      <div className="grid min-w-0 items-start gap-5 min-[962px]:grid-cols-[1.12fr_1fr]">
        <section className="panel grid min-w-0 gap-4 md:gap-5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="rounded bg-muted px-2 py-1 text-[13px] font-medium">
              • Bước {number} trong {count}
            </span>
            <button
              type="button"
              className="inline-flex min-h-10 items-center gap-2 text-[13px] hover:underline"
              onClick={() => show('edit')}
            >
              Chỉnh bước <Pencil size={15} aria-hidden />
            </button>
          </div>
          <h2>{step.task}</h2>
          <p className="leading-relaxed">{step.completionCondition}</p>
          <Editor
            {...props}
            practice
            mode={intent === 'complete' && action.state !== 'blocked' ? 'complete' : 'result'}
            close={(message) => {
              if (message) close(message)
              else void navigate({ to: '/plan', search: { goalId, stepId: action.id } })
            }}
          />
        </section>
        <Reference action={action} goalId={goalId} />
      </div>
      <Dialog.Root
        open={!!dialog}
        onOpenChange={(open) => {
          if (!open) show(undefined)
        }}
      >
        {dialog && (
          <ModalContent
            title={{ edit: 'Chỉnh bước', block: 'Ghi trở ngại', skip: 'Bỏ qua bước' }[dialog]}
          >
            <ModalBody>
              <Editor {...props} mode={dialog} close={close} />
            </ModalBody>
          </ModalContent>
        )}
      </Dialog.Root>
    </div>
  )
}
function Reference({ action, goalId }: { action: Action; goalId: string }) {
  const source = action.sourcePriority
  const ids = source?.basis.evidenceRevisionIds ?? []
  const saved = action.latestResult
  const wanted = [...new Set(saved?.evidenceRevisionId ? [...ids, saved.evidenceRevisionId] : ids)]
  const sources = useSources(goalId, wanted)
  const name = (id: string) => {
    const item = sources.data?.[id]
    return item
      ? `${item.title}, bản ${item.revisionNo}`
      : sources.isPending
        ? 'Đang tải minh chứng…'
        : 'Minh chứng không còn khả dụng'
  }
  return (
    <section aria-label="Tài liệu cho bước luyện" className="panel grid min-w-0 gap-5 md:gap-6">
      <h2>{ids.length ? 'Minh chứng tham chiếu' : 'Kết quả mong đợi'}</h2>
      {ids.length > 0 && (
        <ul className="grid min-w-0 gap-2 rounded-xl bg-primary p-5 text-primary-foreground">
          {ids.map((id) => (
            <li key={id} className="grid min-w-0 gap-3">
              <p className="text-[13px] font-medium text-primary-foreground">{name(id)}</p>
              {sources.data?.[id] && (
                <pre className="max-h-64 min-w-0 overflow-auto whitespace-pre-wrap border-t border-white/20 pt-3 font-mono text-[13px] leading-6">
                  {sources.data[id]?.text}
                </pre>
              )}
            </li>
          ))}
        </ul>
      )}
      {sources.isError && (
        <Button variant="outline" onClick={() => void sources.refetch()}>
          Tải lại minh chứng
        </Button>
      )}
      {saved && (
        <div className="grid gap-2 rounded-lg bg-[#e7eee5] p-4 text-[#3e5d43]">
          <strong>
            {saved.actionRevisionId === action.revisionId ? 'Kết quả đã ghi' : 'Kết quả ở bản cũ'}
          </strong>
          <p className="whitespace-pre-wrap">{saved.note}</p>
          {saved.evidenceRevisionId && <p>Kèm {name(saved.evidenceRevisionId)}</p>}
        </div>
      )}
      <div className="grid gap-2 rounded-lg bg-muted p-4 leading-relaxed">
        {ids.length > 0 && <strong>Kết quả mong đợi</strong>}
        <p>{action.step.expectedOutput}</p>
      </div>
      {source && (
        <div className="grid gap-2">
          <h3 className="font-semibold">Gợi ý</h3>
          <p>{source.reason}</p>
        </div>
      )}
      {source && env.VITE_ENABLE_ASSESSMENTS === 'true' && (
        <Link
          className="inline-flex min-h-10 items-center justify-center gap-2 hover:underline"
          to="/assessments"
          search={{
            goalId,
            assessmentId: source.basis.assessmentId,
            criterionVersionId: source.basis.criterionVersionId,
          }}
        >
          Đọc lại nhận định <ArrowRight size={16} />
        </Link>
      )}
    </section>
  )
}
