import { isAxiosError } from 'axios'
import { useRef, useState } from 'react'
import { type CreateAssessmentRun, useCreateAssessmentRun } from '@/api/generated/assessment'
import type { Goal } from '@/api/generated/uc01-goals'
import type { EvidenceRevision } from '@/api/generated/uc02-evidence'
import { useCancelInferenceRun } from '@/api/generated/uc03-cancel'
import { listMappingProposals } from '@/api/generated/uc03-mapping'
import { Button } from '@/components/ui'
import { useIntent } from '@/lib/use-intent'
import { History } from './history'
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
}: {
  goal: Goal
  sources: EvidenceRevision[]
  pins: string[]
  mappingId?: string
}) {
  const [id, setId] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const intent = useIntent()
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
  async function start() {
    setBusy(true)
    setError('')
    try {
      const basis = {
        goalRevisionId: goal.revisionId,
        evidenceRevisionIds: sources.map((s) => s.revisionId).sort(),
        criterionVersionIds: [...pins].sort(),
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
      if (!('mappingDecisionIds' in accepted.acceptedScope)) throw Error('Wrong task')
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
      setError(
        'Chưa thể xác nhận yêu cầu. Kiểm tra phiên bản và chờ đối chiếu hoàn tất nếu đang chạy, rồi thử lại.',
      )
    } finally {
      setBusy(false)
    }
  }
  const retry = (
    <Button variant="outline" onClick={() => void run.refetch()}>
      Kiểm tra trạng thái
    </Button>
  )
  return (
    <section aria-label="Đánh giá" className="grid min-w-0 gap-3 border-t pt-4">
      <h2>Đánh giá theo tiêu chí</h2>
      <p className="text-sm text-muted-foreground">
        Bản thử nghiệm dùng kết quả giả lập. Hãy kiểm tra lại từng nhận định trước khi chọn ưu tiên.
      </p>
      <p>
        {mappingId
          ? 'Dùng phạm vi đã đối chiếu và các quyết định đã lưu. Liên kết bị từ chối sẽ được loại trừ.'
          : 'Đánh giá trực tiếp các phiên bản đã chọn ở trên.'}
      </p>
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
            <p role="status">Đang đánh giá…</p>
            <div className="flex flex-wrap gap-2">
              {retry}
              <Button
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
      {(!id || (status && status.state !== 'pending')) && (
        <Button
          className="justify-self-start"
          disabled={busy || !sources.length || !pins.length}
          onClick={start}
        >
          {busy ? 'Đang gửi đánh giá…' : id ? 'Đánh giá lại' : 'Bắt đầu đánh giá'}
        </Button>
      )}
      <History key={result?.assessmentId ?? 'browse'} goal={goal} target={result?.assessmentId} />
    </section>
  )
}
