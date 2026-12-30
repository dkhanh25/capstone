import { useNavigate } from '@tanstack/react-router'
import { isAxiosError } from 'axios'
import { LoaderCircle } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'
import { type CreateAssessmentRun, useCreateAssessmentRun } from '@/api/generated/assessment'
import type { Goal } from '@/api/generated/uc01-goals'
import type { EvidenceRevision } from '@/api/generated/uc02-evidence'
import { useCancelInferenceRun } from '@/api/generated/uc03-cancel'
import { listMappingProposals } from '@/api/generated/uc03-mapping'
import { Button } from '@/components/ui'
import { useIntent } from '@/lib/use-intent'

import { useAssessmentRun } from './hooks/use-assessment-run'

async function decisions(id: string, revision: string) {
  const ids: string[] = []
  const seen = new Set<string>()
  let cursor: string | undefined
  do {
    const page = await listMappingProposals(id, { cursor })
    if (page.runId !== id || page.goalRevisionId !== revision || page.currentness !== 'current')
      throw Error('Unavailable mapping')
    for (const p of page.items) if (p.latestDecision) ids.push(p.latestDecision.decisionId)
    cursor = page.nextCursor ?? undefined
    if (cursor && seen.has(cursor)) throw Error('Repeated cursor')
    if (cursor) seen.add(cursor)
  } while (cursor)
  return ids.sort()
}

export function AssessmentPanel({
  goal,
  sources,
  pins,
  mappingId,
  requestIntent,
  validate,
  onBusyChange,
}: {
  goal: Goal
  sources: EvidenceRevision[]
  pins: string[]
  mappingId?: string
  requestIntent?: ReturnType<typeof useIntent>
  validate?: () => Promise<string | undefined>
  onBusyChange?: (busy: boolean) => void
}) {
  const [id, setId] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const localIntent = useIntent()
  const intent = requestIntent ?? localIntent
  const pending = useRef<{ selection: string; data: CreateAssessmentRun } | null>(null)
  const create = useCreateAssessmentRun()
  const run = useAssessmentRun(id)
  const cancel = useCancelInferenceRun()
  const status = run.data
  const result =
    status?.state === 'succeeded' &&
    !('taskKind' in status) &&
    status.id === id &&
    status.resultRefs.length === 1
      ? status.resultRefs[0]
      : undefined
  const navigate = useNavigate()
  const assessmentId = result?.assessmentId
  useEffect(() => {
    if (assessmentId)
      void navigate({ to: '/assessments', search: { goalId: goal.id, assessmentId } })
  }, [assessmentId, goal.id, navigate])
  const targets = pins.filter((id) =>
    goal.criteria.some((c) => c.role === 'target' && c.criterionVersionId === id),
  )
  const limitError =
    mappingId && targets.length !== pins.length
      ? 'Để đánh giá, hãy đối chiếu lại chỉ với các tiêu chí mục tiêu.'
      : sources.length > 5
        ? 'Chọn tối đa 5 minh chứng.'
        : targets.length > 6
          ? 'Chọn tối đa 6 tiêu chí mục tiêu.'
          : sources.reduce((total, source) => total + Array.from(source.text).length, 0) > 20000
            ? 'Tổng độ dài minh chứng vượt quá 20.000 ký tự. Hãy bỏ bớt minh chứng.'
            : ''
  const submitting = useRef(false)
  async function start() {
    if (submitting.current) return
    submitting.current = true
    onBusyChange?.(true)
    setBusy(true)
    setError('')
    try {
      if (await validate?.()) return
      const basis = {
        goalRevisionId: goal.revisionId,
        evidenceRevisionIds: sources.map((s) => s.revisionId).sort(),
        criterionVersionIds: targets.sort(),
      }
      const selection = JSON.stringify([basis, mappingId])
      if (pending.current?.selection !== selection) {
        const mappingDecisionIds = mappingId ? await decisions(mappingId, goal.revisionId) : []
        pending.current = {
          selection,
          data: { taskKind: 'assessment', ...basis, mappingDecisionIds },
        }
      }
      const data = pending.current.data
      const accepted = await create.mutateAsync({
        id: goal.id,
        data,
        headers: { 'Idempotency-Key': intent.key(data) },
      })
      const scope = accepted.acceptedScope
      const sameIds = (ids: string[], expected: string[]) =>
        ids.length === expected.length && expected.every((id) => ids.includes(id))
      if (
        !('mappingDecisionIds' in scope) ||
        scope.goalRevisionId !== data.goalRevisionId ||
        !sameIds(scope.criterionVersionIds, data.criterionVersionIds) ||
        !sameIds(scope.evidenceRevisionIds, data.evidenceRevisionIds) ||
        !sameIds(scope.mappingDecisionIds, data.mappingDecisionIds)
      ) {
        setError(
          'Máy chủ đã nhận phạm vi khác với lựa chọn. Hãy kiểm tra lịch sử trước khi gửi lại.',
        )
        return
      }
      setId(accepted.id)
      intent.clear()
      pending.current = null
    } catch (err) {
      if (
        isAxiosError(err) &&
        err.response &&
        [400, 401, 404, 409, 415, 422].includes(err.response.status)
      ) {
        intent.clear()
        pending.current = null
      }
      if (isAxiosError(err) && err.response?.data?.code === 'budget_unavailable') {
        setError('Tạm hết ngân sách đánh giá. Bạn vẫn có thể tự thêm bước vào kế hoạch.')
        return
      }
      if (isAxiosError(err) && err.response?.status === 429) {
        setError(
          err.response.data?.code === 'admission_limited'
            ? 'Bạn đã có quá nhiều lượt đang chờ. Hãy đợi một lượt hoàn tất rồi thử lại.'
            : 'Có quá nhiều yêu cầu. Hãy đợi một lát rồi thử lại.',
        )
        return
      }
      if (isAxiosError(err) && err.response?.status === 404) {
        setError('Không còn truy cập được dữ liệu đã chọn. Hãy tải lại mục tiêu và chọn lại.')
        return
      }
      if (isAxiosError(err) && err.response?.data?.code === 'invalid_input') {
        setError('Dữ liệu gửi đi chưa hợp lệ. Vui lòng kiểm tra lại lựa chọn trước khi gửi.')
        return
      }
      if (isAxiosError(err) && err.response?.status === 422) {
        setError(
          'Phạm vi đã thay đổi hoặc vượt giới hạn. Quay lại để kiểm tra minh chứng và tiêu chí.',
        )
        return
      }
      setError(
        'Chưa thể xác nhận yêu cầu. Kiểm tra phiên bản và chờ đối chiếu hoàn tất nếu đang chạy, rồi thử lại.',
      )
    } finally {
      submitting.current = false
      onBusyChange?.(false)
      setBusy(false)
    }
  }
  const retry = (
    <Button variant="outline" onClick={() => void run.refetch()}>
      Kiểm tra trạng thái
    </Button>
  )
  return (
    <section aria-label="Đánh giá" className="grid min-w-0 gap-4 border-t pt-6">
      <h2>Đánh giá theo tiêu chí</h2>
      {mappingId && (
        <p>
          Dùng phạm vi đã đối chiếu và các quyết định đã lưu. Liên kết bị từ chối sẽ được loại trừ.
        </p>
      )}
      {error && <p role="alert">{error}</p>}
      {id &&
        (run.isError ? (
          <>
            <p role="alert">Chưa đọc được trạng thái đánh giá.</p>
            {retry}
          </>
        ) : !status ? (
          <p role="status">Đang tải trạng thái…</p>
        ) : status.state === 'pending' ? (
          <>
            <p role="status" className="flex items-center gap-3">
              <LoaderCircle aria-hidden size={18} className="shrink-0 motion-safe:animate-spin" />
              Đang đánh giá, thường mất khoảng một phút. Bạn có thể rời trang, kết quả sẽ nằm trong
              lịch sử đánh giá.
            </p>
            <div className="flex flex-wrap gap-2">
              <Button
                variant="outline"
                disabled={cancel.isPending}
                onClick={() => cancel.mutate({ id }, { onSettled: () => void run.refetch() })}
              >
                Hủy đánh giá
              </Button>
            </div>
            {cancel.isError && <p role="alert">Chưa xác nhận được yêu cầu hủy.</p>}
          </>
        ) : (
          <p role="status">
            {result
              ? 'Đã hoàn tất đánh giá.'
              : status.state === 'canceled'
                ? 'Đã hủy đánh giá.'
                : status.reason === 'timed_out'
                  ? 'Đánh giá đã hết thời gian.'
                  : 'Đánh giá không có kết quả hợp lệ.'}
          </p>
        ))}
      {limitError && <p role="alert">{limitError}</p>}
      {(!id || (status && status.state !== 'pending')) && (
        <>
          <Button
            variant={mappingId ? 'outline' : 'default'}
            className="justify-self-start"
            disabled={busy || !sources.length || !targets.length || !!limitError}
            aria-describedby="assessment-hint"
            onClick={start}
          >
            {busy ? 'Đang gửi đánh giá…' : id ? 'Đánh giá lại' : 'Xác nhận gửi AI để đánh giá'}
          </Button>
          <p id="assessment-hint" className="text-sm text-muted-foreground">
            {!sources.length
              ? 'Đánh dấu “Dùng bản này để đánh giá” ở minh chứng phía trên trước.'
              : !targets.length
                ? 'Chọn ít nhất một tiêu chí chính trước.'
                : 'Nội dung đã chọn sẽ được gửi tới dịch vụ AI bên ngoài để phân tích.'}
          </p>
        </>
      )}
    </section>
  )
}
