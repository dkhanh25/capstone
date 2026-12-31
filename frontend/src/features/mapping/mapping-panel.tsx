import { useQueryClient } from '@tanstack/react-query'
import { useNavigate } from '@tanstack/react-router'
import { isAxiosError } from 'axios'
import { useEffect, useRef, useState } from 'react'
import { type CreateMappingRun, useCreateAssessmentRun } from '@/api/generated/assessment'
import type { Goal } from '@/api/generated/uc01-goals'
import { useCancelInferenceRun } from '@/api/generated/uc03-cancel'
import { useListMappingProposals } from '@/api/generated/uc03-mapping'
import { env } from '@/app/config'
import { Button } from '@/components/ui'
import { ModalBody, ModalContent } from '@/components/ui/modal'
import { Sheet } from '@/components/ui/sheet'
import { AssessmentPanel, useAssessmentRun } from '@/features/assessments'
import { Catalog } from '@/features/criteria'
import { Review } from './review'
import { conditionsFor, type Scope, useIntent } from './scope'
import { checkSelection, type SelectedSource, type Step, sourceError } from './selection'
import { SourcePicker } from './source-picker'

const mapping = env.VITE_ENABLE_MAPPING === 'true'
const assessment = env.VITE_ENABLE_ASSESSMENTS === 'true'

export function MappingPanel({
  goal,
  sources,
  remove,
  step,
  change,
  close,
  updateSources,
}: {
  close?: () => void
  updateSources?: (s: SelectedSource[]) => void
  goal: Goal
  sources: SelectedSource[]
  remove: (id: string) => void
  step: Step
  change: (step: Step) => void
}) {
  const client = useQueryClient()
  const [choices, setChoices] = useState<Record<string, boolean>>({})
  const [choosing, setChoosing] = useState(false)
  const [direct, setDirect] = useState(!mapping)
  const [scope, setScope] = useState<Scope & { pins: string[] }>()
  const [progressTitle, titleProgress] = useState('Đang đối chiếu')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [reviewed, setReviewed] = useState('')
  const locked = useRef(false)
  const heading = useRef<HTMLHeadingElement>(null)
  const previous = useRef(step)
  const selected = goal.criteria.filter(
    (c) => c.title && (choices[c.criterionVersionId] ?? c.role === 'target'),
  )
  const pins = selected.map((c) => c.criterionVersionId)
  const invalidSources = sourceError(sources)
  const invalidCriteria = !pins.length
    ? 'Chọn ít nhất một tiêu chí.'
    : pins.length > 6
      ? 'Chọn tối đa 6 tiêu chí.'
      : direct && selected.some((c) => c.role !== 'target')
        ? 'Chỉ dùng tiêu chí chính khi đánh giá trực tiếp.'
        : ''
  const canReview = !invalidSources && !invalidCriteria
  const stale = step === 'review' && reviewed !== goal.revisionId
  useEffect(() => {
    if (previous.current !== step) {
      previous.current = step
      heading.current?.focus()
    }
  }, [step])
  function go(next: Step) {
    setError('')
    setChoosing(false)
    if (next === 'review') setReviewed(goal.revisionId)
    change(next)
  }
  async function validate() {
    try {
      const issue = await checkSelection(client, goal, sources, remove)
      if (!issue) return
      setScope(undefined)
      change(issue.step)
      setError(issue.message)
      return issue.message
    } catch {
      const message = 'Chưa kiểm tra được phiên bản. Hãy thử lại trước khi gửi.'
      setError(message)
      return message
    }
  }
  const intent = useIntent()
  const directIntent = useIntent()
  const create = useCreateAssessmentRun()
  async function start() {
    if (locked.current || !canReview || stale) return
    locked.current = true
    setBusy(true)
    setError('')
    try {
      const conditions = (
        await Promise.all(
          goal.criteria.filter((p) => pins.includes(p.criterionVersionId)).map(conditionsFor),
        )
      ).flat()
      if (await validate()) return
      const data: CreateMappingRun = {
        taskKind: 'mapping',
        goalRevisionId: goal.revisionId,
        evidenceRevisionIds: sources.map((s) => s.revisionId).sort(),
        criterionVersionIds: [...pins].sort(),
      }
      const result = await create.mutateAsync({
        id: goal.id,
        data,
        headers: { 'Idempotency-Key': intent.key(data) },
      })
      const accepted = result.acceptedScope
      const sameSet = (a: string[], b: string[]) =>
        a.length === b.length && [...a].sort().every((id, i) => id === b[i])
      if (
        !('evidenceRevisionIds' in accepted) ||
        'mappingDecisionIds' in accepted ||
        accepted.goalRevisionId !== data.goalRevisionId ||
        !sameSet(accepted.evidenceRevisionIds, data.evidenceRevisionIds) ||
        !sameSet(accepted.criterionVersionIds, data.criterionVersionIds)
      )
        throw new Error('Unexpected mapping scope')
      intent.clear()
      titleProgress('Đang đối chiếu')
      setScope({ pins, id: result.id, goalRevisionId: goal.revisionId, sources, conditions })
    } catch (err) {
      const status = isAxiosError(err) ? err.response?.status : undefined
      if (status === 422 || status === 404) {
        intent.clear()
        setError(
          'Phạm vi đã thay đổi hoặc không còn khả dụng. Quay lại để kiểm tra phiên bản và tiêu chí.',
        )
      } else if (status === 429) {
        setError('Có quá nhiều yêu cầu. Hãy chờ một lát rồi thử lại.')
      } else {
        setError('Không thể bắt đầu đối chiếu. Kiểm tra kết nối và thử lại với phạm vi đã chọn.')
      }
    } finally {
      locked.current = false
      setBusy(false)
    }
  }

  const titles = {
    sources: 'Chọn phiên bản minh chứng',
    criteria: 'Chọn tiêu chí',
    review: 'Kiểm tra phạm vi',
  }
  return (
    <Sheet
      open
      onOpenChange={(open) => {
        if (!open && !busy) close?.()
      }}
    >
      <ModalContent
        title={scope ? progressTitle : titles[step]}
        className="max-w-[514px] rounded-[14px] bg-card max-sm:h-fit max-sm:max-h-[92dvh] max-sm:w-[calc(100%-28px)] max-sm:rounded-[14px] [&>div:first-child]:mx-6 [&>div:first-child]:border-b [&>div:first-child]:px-0 [&_h2]:text-[22px]"
        onInteractOutside={(e) => e.preventDefault()}
        focusField={false}
      >
        <ModalBody className="gap-[18px] pt-[18px] text-[13px]">
          <h3 className="sr-only" id="selected-evidence" tabIndex={-1} ref={heading}>
            {titles[step]}
          </h3>
          {error && <p role="alert">{error}</p>}
          {scope ? (
            <Progress
              goal={goal}
              pins={scope.pins}
              titleProgress={titleProgress}
              busy={busy}
              scope={scope}
              reset={() => {
                setScope(undefined)
                go('sources')
              }}
            />
          ) : step === 'sources' ? (
            <SourcePicker
              goalId={goal.id}
              sources={sources}
              update={updateSources}
              close={close}
              next={() => go(invalidCriteria ? 'criteria' : 'review')}
              criteria={() => go('criteria')}
            />
          ) : step === 'criteria' ? (
            <>
              <p>
                {goal.title}, bản {goal.revisionNo}. Đã chọn {sources.length} minh chứng.
              </p>
              {invalidSources && <p role="alert">{invalidSources}</p>}
              {mapping && assessment && (
                <fieldset className="grid gap-2">
                  <legend className="mb-2 font-medium">Cách phân tích</legend>
                  <label className="assessment-choice">
                    <input
                      type="radio"
                      name="analysis"
                      checked={!direct}
                      onChange={() => setDirect(false)}
                    />
                    Đối chiếu trước để duyệt liên kết
                  </label>
                  <label className="assessment-choice">
                    <input
                      type="radio"
                      name="analysis"
                      checked={direct}
                      onChange={() => setDirect(true)}
                    />
                    Đánh giá trực tiếp
                  </label>
                </fieldset>
              )}
              <fieldset className="grid min-w-0 gap-2">
                <legend className="mb-2 font-medium">Tiêu chí của mục tiêu</legend>
                {goal.criteria.map(
                  ({ criterionVersionId: id, title, versionLabel, scope, role }) => (
                    <label key={id} className="assessment-choice">
                      <input
                        type="checkbox"
                        disabled={!title || (role !== 'target' && !mapping)}
                        checked={pins.includes(id)}
                        onChange={(e) => setChoices({ ...choices, [id]: e.target.checked })}
                      />
                      <span className="grid min-w-0 gap-1">
                        <strong>{title ?? 'Không khả dụng'}</strong>
                        <small>
                          {scope === 'personal' ? 'Cá nhân' : 'Chung'} · Bản {versionLabel}
                          {role === 'exploration' && ' · Khám phá, chỉ dùng để đối chiếu'}
                        </small>
                      </span>
                    </label>
                  ),
                )}
              </fieldset>
              <Button
                variant="outline"
                className="justify-self-start"
                aria-expanded={choosing}
                onClick={() => setChoosing(!choosing)}
              >
                {choosing ? 'Thu gọn bộ tiêu chí' : 'Chọn từ bộ tiêu chí chung'}
              </Button>
              {choosing && (
                <Catalog
                  goal={goal}
                  onAttached={(id) => {
                    setChoices({ ...choices, [id]: true })
                    setChoosing(false)
                    heading.current?.focus()
                  }}
                />
              )}
              {invalidCriteria && <p role="status">{invalidCriteria}</p>}
              <div className="flex flex-wrap gap-2">
                <Button variant="outline" onClick={() => go('sources')}>
                  Quay lại
                </Button>
                {!choosing && (
                  <Button disabled={!canReview} onClick={() => go('review')}>
                    Xem phạm vi
                  </Button>
                )}
              </div>
            </>
          ) : (
            <>
              {step === 'review' && (
                <>
                  <p>
                    <strong>{goal.title}</strong>, bản {goal.revisionNo}
                  </p>
                  <h3>Minh chứng ({sources.length})</h3>
                </>
              )}
              {sources.map((s) => (
                <div
                  className="flex flex-wrap items-center justify-between gap-2"
                  key={s.revisionId}
                >
                  {step === 'review' ? (
                    <details className="min-w-0">
                      <summary className="cursor-pointer">
                        {s.title}, bản {s.revisionNo}
                      </summary>
                      <p className="mt-2 max-h-48 overflow-y-auto whitespace-pre-wrap rounded-lg bg-muted p-3 text-sm">
                        {s.text}
                      </p>
                    </details>
                  ) : (
                    <span>
                      {s.title}, bản {s.revisionNo}
                    </span>
                  )}
                </div>
              ))}
              {invalidSources && <p role="status">{invalidSources}</p>}
              <h3>Tiêu chí ({pins.length})</h3>
              {selected.map((c) => (
                <p key={c.criterionVersionId}>
                  {c.title}, bản {c.versionLabel} ({c.scope === 'personal' ? 'Cá nhân' : 'Chung'}
                  {c.role === 'exploration' && ', khám phá'})
                </p>
              ))}
              {stale ? (
                <p role="alert">Mục tiêu đã thay đổi. Quay lại để kiểm tra tiêu chí.</p>
              ) : (
                invalidCriteria && <p role="alert">{invalidCriteria}</p>
              )}
              <p>
                Nội dung các bản minh chứng và tiêu chí trên sẽ được gửi tới dịch vụ AI bên ngoài để{' '}
                {direct ? 'đánh giá' : 'đối chiếu'}. Chỉ gửi khi bạn xác nhận.
              </p>
              {!direct && (
                <p className="description">
                  Đề xuất chỉ để tham khảo. Xác nhận liên kết không đồng nghĩa với đạt tiêu chí.
                </p>
              )}
              <div className="flex flex-wrap gap-2">
                <Button variant="outline" disabled={busy} onClick={() => go('criteria')}>
                  Quay lại
                </Button>
                {!direct && (
                  <Button disabled={busy || stale || !canReview} onClick={start}>
                    {busy ? 'Đang gửi…' : 'Xác nhận gửi AI để đối chiếu'}
                  </Button>
                )}
              </div>
            </>
          )}
          {scope && scope.goalRevisionId !== goal.revisionId && (
            <p role="alert">Mục tiêu đã thay đổi. Hãy chọn lại phạm vi để đánh giá.</p>
          )}
          {assessment && step === 'review' && direct && !stale && canReview && (
            <AssessmentPanel
              goal={goal}
              sources={sources}
              requestIntent={directIntent}
              pins={pins}
              validate={validate}
              onBusyChange={setBusy}
            />
          )}
        </ModalBody>
      </ModalContent>
    </Sheet>
  )
}

function Progress({
  titleProgress,
  scope,
  reset,
  busy,
  goal,
  pins,
}: {
  titleProgress: (s: string) => void
  scope: Scope
  reset: () => void
  busy: boolean
  goal: Goal
  pins: string[]
}) {
  const run = useAssessmentRun(scope.id)
  const cancel = useCancelInferenceRun()
  const status = run.data
  const navigate = useNavigate()
  const success =
    status?.id === scope.id &&
    'taskKind' in status &&
    status.taskKind === 'mapping' &&
    status.state === 'succeeded' &&
    !status.resultRefs.length
  const proposals = useListMappingProposals(scope.id, undefined, {
    query: { enabled: success && assessment },
  })
  const ready =
    success &&
    assessment &&
    proposals.data?.runId === scope.id &&
    proposals.data.goalRevisionId === scope.goalRevisionId &&
    !!proposals.data.items.length
  useEffect(() => {
    if (ready)
      void navigate({
        to: '/assessments',
        search: {
          goalId: goal.id,
          mapping: {
            runId: scope.id,
            revision: scope.goalRevisionId,
            sources: scope.sources.map((s) => s.revisionId),
            pins,
          },
        },
      })
  }, [ready, goal.id, scope, pins, navigate])
  const empty = success && assessment && proposals.isSuccess && !proposals.data.items.length
  useEffect(() => {
    titleProgress(
      empty
        ? 'Chưa đủ căn cứ'
        : run.isError || status?.state === 'failed' || status?.state === 'canceled'
          ? 'Đối chiếu chưa hoàn tất'
          : 'Đang đối chiếu',
    )
  }, [empty, run.isError, status?.state, titleProgress])
  const retry = (
    <Button variant="outline" onClick={() => void run.refetch()}>
      Kiểm tra lại
    </Button>
  )
  const again = (
    <Button variant="outline" disabled={busy} onClick={reset}>
      {empty ? 'Chọn nguồn khác' : 'Thử lại'}
    </Button>
  )
  if (run.isError)
    return (
      <>
        <p role="alert">Không đọc được trạng thái đối chiếu.</p>
        {retry}
        {again}
      </>
    )
  if (!status) return <p role="status">Đang tải…</p>
  if (
    status.id !== scope.id ||
    !('taskKind' in status) ||
    status.taskKind !== 'mapping' ||
    status.resultRefs.length
  )
    return (
      <>
        <p role="alert">Phản hồi không hợp lệ.</p>
        {again}
      </>
    )
  return (
    <>
      {status.state === 'pending' && (
        <p className="rounded-lg bg-muted p-3 text-xs">
          {scope.sources.map((s) => `${s.title}, bản ${s.revisionNo}`).join('; ')}
        </p>
      )}
      {status.state === 'pending' ? (
        <>
          <progress aria-label="Đang đối chiếu" className="h-1 w-full accent-[#fa5319]" />
          <p role="status">Đang đối chiếu, thường mất khoảng một phút…</p>
          <div className="flex flex-wrap gap-2">
            <Button
              variant="outline"
              disabled={cancel.isPending}
              onClick={() =>
                cancel.mutate({ id: scope.id }, { onSettled: () => void run.refetch() })
              }
            >
              Dừng lượt
            </Button>
          </div>
          {cancel.isError && <p role="alert">Chưa xác nhận được yêu cầu hủy.</p>}
        </>
      ) : (
        <>
          {status.state === 'succeeded' ? (
            !assessment ? (
              <Review scope={scope} />
            ) : proposals.isError ? (
              <Button onClick={() => void proposals.refetch()}>Tải lại đề xuất</Button>
            ) : proposals.isPending || ready ? (
              <p role="status">Đang mở nhận định…</p>
            ) : proposals.data.runId !== scope.id ||
              proposals.data.goalRevisionId !== scope.goalRevisionId ? (
              <p role="alert">Phản hồi không hợp lệ.</p>
            ) : (
              <div className="grid gap-2 rounded-lg bg-[#fce9dd] p-4 text-ring" role="status">
                <p>
                  {proposals.data.noAssociationReason ??
                    'Nguồn này chưa có liên kết với bộ tiêu chí. Hãy thử xem lại phiên bản hoặc chọn nguồn khác.'}
                </p>
              </div>
            )
          ) : (
            <p role="status" className="rounded-lg bg-[#fce9dd] p-4 text-ring">
              {status.state === 'canceled'
                ? 'Đã hủy đối chiếu.'
                : status.reason === 'timed_out'
                  ? 'Đã hết thời gian đối chiếu.'
                  : 'Đối chiếu thất bại. Không có đề xuất khả dụng.'}
            </p>
          )}
          {!ready && (
            <div className="flex flex-wrap gap-2">
              {again}
              <Button variant="outline" asChild>
                <a href={`/plan?goalId=${encodeURIComponent(goal.id)}`}>Mở kế hoạch</a>
              </Button>
            </div>
          )}
        </>
      )}
    </>
  )
}
