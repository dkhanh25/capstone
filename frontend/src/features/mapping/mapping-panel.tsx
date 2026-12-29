import { useState } from 'react'
import { type CreateMappingRun, useCreateAssessmentRun } from '@/api/generated/assessment'
import type { Goal } from '@/api/generated/uc01-goals'
import type { EvidenceRevision } from '@/api/generated/uc02-evidence'
import { useCancelInferenceRun } from '@/api/generated/uc03-cancel'
import { env } from '@/app/config'
import { Button } from '@/components/ui'
import { AssessmentPanel, useAssessmentRun } from '@/features/assessments'
import { Catalog } from '@/features/criteria'
import { Review } from './review'
import { conditionsFor, type Scope, useIntent } from './scope'

export function MappingPanel({
  goal,
  sources,
  remove,
}: {
  goal: Goal
  sources: EvidenceRevision[]
  remove: (id: string) => void
}) {
  const [pins, setPins] = useState<string[]>(() =>
    goal.criteria.filter((c) => c.role === 'target' && c.title).map((c) => c.criterionVersionId),
  )

  const [choosing, setChoosing] = useState(false)
  const mapping = env.VITE_ENABLE_MAPPING === 'true'
  const heading = mapping ? 'Đối chiếu minh chứng' : 'Chọn minh chứng và tiêu chí'
  const [scope, setScope] = useState<Scope>()
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const intent = useIntent()
  const create = useCreateAssessmentRun()
  async function start() {
    setBusy(true)
    setError('')
    try {
      const conditions = (
        await Promise.all(
          goal.criteria.filter((p) => pins.includes(p.criterionVersionId)).map(conditionsFor),
        )
      ).flat()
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
      setScope({ id: result.id, goalRevisionId: goal.revisionId, sources, conditions })
    } catch {
      setError('Không thể bắt đầu. Kiểm tra quyền truy cập và phiên bản đã chọn rồi thử lại.')
    } finally {
      setBusy(false)
    }
  }
  return (
    <section
      aria-label={heading}
      className="panel mt-4 grid min-w-0 gap-4 [overflow-wrap:anywhere]"
    >
      <h2>{heading}</h2>
      {mapping && (
        <p>
          Mục tiêu bản {goal.revisionNo} · Đề xuất chỉ để tham khảo. Xác nhận liên kết không đồng
          nghĩa với đạt tiêu chí.
        </p>
      )}
      {scope ? (
        <Progress scope={scope} reset={() => setScope(undefined)} />
      ) : (
        <>
          <fieldset disabled={busy} className="grid min-w-0 gap-3">
            <legend className="mb-2 font-medium">Minh chứng</legend>
            {sources.length === 0 && (
              <p className="text-muted-foreground">Chưa chọn minh chứng nào.</p>
            )}
            {sources.map((s) => (
              <div key={s.revisionId} className="flex flex-wrap items-center justify-between gap-2">
                <span>
                  {s.title}, bản {s.revisionNo}
                </span>
                <Button variant="outline" size="sm" onClick={() => remove(s.revisionId)}>
                  Bỏ chọn
                </Button>
              </div>
            ))}
          </fieldset>
          <fieldset disabled={busy} className="grid min-w-0 gap-2">
            <legend className="mb-2 font-medium">Tiêu chí của mục tiêu</legend>
            {!goal.criteria.some((c) => c.role === 'target' && c.title) && (
              <>
                <p>
                  Để đánh giá minh chứng, hãy gắn ít nhất một tiêu chí với vai trò Mục tiêu. Bạn vẫn
                  có thể lưu minh chứng để dùng sau.
                </p>
                <Button
                  variant="outline"
                  className="justify-self-start"
                  aria-expanded={choosing}
                  onClick={() => setChoosing(!choosing)}
                >
                  {choosing ? 'Thu gọn bộ tiêu chí' : 'Chọn từ bộ tiêu chí chung'}
                </Button>
                {choosing && <Catalog goal={goal} />}
              </>
            )}
            {goal.criteria.map(({ criterionVersionId: id, title, versionLabel, scope, role }) => (
              <label key={id} className="assessment-choice">
                <input
                  type="checkbox"
                  disabled={!title || (role !== 'target' && !mapping)}
                  checked={pins.includes(id)}
                  onChange={(e) =>
                    setPins(e.target.checked ? [...pins, id] : pins.filter((v) => v !== id))
                  }
                />
                <span className="grid min-w-0 gap-1">
                  <strong>{title ?? 'Không khả dụng'}</strong>
                  <small>
                    {scope === 'personal' ? 'Cá nhân' : 'Chung'} · Bản {versionLabel}
                    {role === 'exploration' && ' · Khám phá, chỉ dùng để đối chiếu'}
                  </small>
                </span>
              </label>
            ))}
          </fieldset>
          {error && <p role="alert">{error}</p>}
          {mapping && (
            <Button
              className="justify-self-start"
              disabled={busy || !sources.length || !pins.length}
              onClick={start}
            >
              {busy ? 'Đang gửi…' : 'Bắt đầu đối chiếu'}
            </Button>
          )}
        </>
      )}
      {env.VITE_ENABLE_ASSESSMENTS === 'true' && (
        <AssessmentPanel
          goal={goal}
          sources={scope?.sources ?? sources}
          pins={pins}
          mappingId={scope?.id}
        />
      )}
    </section>
  )
}

function Progress({ scope, reset }: { scope: Scope; reset: () => void }) {
  const run = useAssessmentRun(scope.id)
  const cancel = useCancelInferenceRun()
  const status = run.data
  const retry = (
    <Button variant="outline" onClick={() => void run.refetch()}>
      Kiểm tra lại
    </Button>
  )
  const again = (
    <Button variant="outline" onClick={reset}>
      Chọn lại phạm vi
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
      <p className="description">
        Đã gửi {scope.sources.map((s) => `${s.title}, bản ${s.revisionNo}`).join('; ')}
      </p>
      {status.state === 'pending' ? (
        <>
          <p role="status">Đang đối chiếu, thường mất khoảng một phút…</p>
          <div className="flex flex-wrap gap-2">
            <Button
              variant="outline"
              disabled={cancel.isPending}
              onClick={() =>
                cancel.mutate({ id: scope.id }, { onSettled: () => void run.refetch() })
              }
            >
              Hủy đối chiếu
            </Button>
          </div>
          {cancel.isError && <p role="alert">Chưa xác nhận được yêu cầu hủy.</p>}
        </>
      ) : (
        <>
          {status.state === 'succeeded' ? (
            <Review scope={scope} />
          ) : (
            <p role="status">
              {status.state === 'canceled'
                ? 'Đã hủy đối chiếu.'
                : status.reason === 'timed_out'
                  ? 'Đã hết thời gian đối chiếu.'
                  : 'Đối chiếu thất bại. Không có đề xuất khả dụng.'}
            </p>
          )}
          {again}
        </>
      )}
    </>
  )
}
