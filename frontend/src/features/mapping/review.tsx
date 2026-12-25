import { useForm, useStore } from '@tanstack/react-form'
import { useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { useState } from 'react'
import {
  type Association,
  type CreateDecision,
  type DecisionChoice,
  getListMappingProposalsQueryKey,
  type Proposal,
  useListMappingProposals,
  useRecordMappingDecision,
} from '@/api/generated/uc03-mapping'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { condition, passage, type Scope, useIntent, valid } from './scope'

export function Review({ scope }: { scope: Scope }) {
  const [cursor, setCursor] = useState<string>()
  const [notice, setNotice] = useState('')
  const query = useListMappingProposals(
    scope.id,
    { cursor },
    { query: { staleTime: 0, refetchOnWindowFocus: true } },
  )
  if (query.isError)
    return (
      <>
        <p role="alert">Không thể xem đề xuất. Kiểm tra lại quyền truy cập.</p>
        <Button onClick={() => void query.refetch()}>Tải lại</Button>
      </>
    )
  if (query.isPending) return <p role="status">Đang tải đề xuất…</p>
  const page = query.data
  const historical = page.currentness === 'historical'
  if (
    page.runId !== scope.id ||
    page.goalRevisionId !== scope.goalRevisionId ||
    page.items.some((p) => {
      const d = p.latestDecision
      return (
        !valid(scope, p.original) ||
        (d &&
          (d.proposalId !== p.proposalId ||
            (d.choice === 'reject'
              ? d.association !== null
              : !d.association || !valid(scope, d.association))))
      )
    })
  )
    return <p role="alert">Đề xuất không khớp dữ liệu đã gửi.</p>
  return (
    <>
      <p>Phương pháp · {page.methodVersion}</p>
      {notice && <p role="status">{notice}</p>}
      {historical && (
        <p role="status">Kết quả lịch sử, chỉ xem. Chọn phiên bản mới nhất để đối chiếu lại.</p>
      )}
      {!page.items.length && <p>{page.noAssociationReason ?? 'Không có đề xuất.'}</p>}
      {scope.conditions.map((c) => {
        const group = page.items.filter((p) => condition(scope, p.original) === c)
        return group.length ? (
          <section className="grid min-w-0 gap-3" key={`${c.criterionVersionId}:${c.conditionRef}`}>
            <h3 className="font-semibold">{c.label}</h3>
            {group.map((p) => (
              <article
                id={`proposal-${p.proposalId}`}
                key={p.proposalId}
                className="grid min-w-0 gap-3 rounded-xl border p-4"
              >
                <strong>Đề xuất gốc</strong>
                <Quote scope={scope} link={p.original} />
                <p>{p.reason}</p>
                {p.latestDecision ? (
                  <div className="grid gap-2">
                    <strong>Quyết định của bạn · {labels[p.latestDecision.choice]}</strong>
                    {p.latestDecision.association && (
                      <>
                        <p>{condition(scope, p.latestDecision.association)?.label}</p>
                        <Quote scope={scope} link={p.latestDecision.association} />
                      </>
                    )}
                    {p.latestDecision.reason && <p>{p.latestDecision.reason}</p>}
                  </div>
                ) : (
                  <p>Tạm thời · chưa duyệt</p>
                )}
                {!historical && (
                  <DecisionForm
                    key={p.latestDecision?.decisionId ?? 'new'}
                    scope={scope}
                    proposal={p}
                    notify={setNotice}
                  />
                )}
              </article>
            ))}
          </section>
        ) : null
      })}
      <div className="flex flex-wrap gap-2">
        {cursor && (
          <Button variant="outline" onClick={() => setCursor(undefined)}>
            Đề xuất đầu tiên
          </Button>
        )}
        {page.nextCursor && (
          <Button onClick={() => setCursor(page.nextCursor ?? undefined)}>Đề xuất tiếp theo</Button>
        )}
      </div>
    </>
  )
}
const labels = { confirm: 'Xác nhận', correct: 'Điều chỉnh', reject: 'Từ chối' }
function Quote({ scope, link }: { scope: Scope; link: Association }) {
  const source = scope.sources.find((s) => s.revisionId === link.evidenceRevisionId)
  return (
    <blockquote className="rounded-lg bg-muted p-3 whitespace-pre-wrap">
      {link.excerpt}
      <footer className="description">
        {source?.title} · Bản {source?.revisionNo} · [{link.start}, {link.end})
      </footer>
    </blockquote>
  )
}
function DecisionForm({
  scope,
  proposal,
  notify,
}: {
  scope: Scope
  proposal: Proposal
  notify: (s: string) => void
}) {
  const initial = proposal.latestDecision?.association ?? proposal.original
  const client = useQueryClient()
  const save = useRecordMappingDecision()
  const intent = useIntent()
  const [error, setError] = useState('')
  const form = useForm({
    defaultValues: {
      choice: '' as DecisionChoice | '',
      reason: '',
      index: scope.conditions.findIndex(
        (c) =>
          c.criterionVersionId === initial.criterionVersionId &&
          c.conditionRef === initial.conditionRef,
      ),
      revision: initial.evidenceRevisionId,
      start: String(initial.start),
      end: String(initial.end),
    },
    onSubmit: async ({ value }) => {
      if (!value.choice) return
      const base = {
        expectedDecisionId: proposal.latestDecision?.decisionId ?? null,
        reason: value.reason.trim() || null,
      }
      const data: CreateDecision =
        value.choice === 'correct'
          ? { ...base, choice: value.choice, correction: target }
          : { ...base, choice: value.choice, correction: null }
      setError('')
      notify('')
      const refresh = () =>
        client.invalidateQueries({ queryKey: getListMappingProposalsQueryKey(scope.id) })
      try {
        await save.mutateAsync({
          id: proposal.proposalId,
          data,
          headers: { 'Idempotency-Key': intent.key(data) },
        })
        intent.clear()
        await refresh()
        notify('Đã lưu quyết định.')
      } catch (err) {
        const status = isAxiosError(err) ? err.response?.status : undefined
        if (status === 409 || status === 404 || status === 401) {
          intent.clear()
          notify('Dữ liệu đã thay đổi. Kiểm tra lại trước khi quyết định.')
          await refresh()
        } else
          setError(
            status === 422
              ? 'Kiểm tra lại đoạn trích và điều kiện.'
              : 'Chưa xác nhận được kết quả lưu. Thử lại với cùng nội dung.',
          )
      }
    },
  })
  const v = useStore(form.store, (s) => s.values)
  const c = scope.conditions[v.index]
  const target = {
    criterionVersionId: c?.criterionVersionId ?? '',
    conditionRef: c?.conditionRef ?? '',
    evidenceRevisionId: v.revision,
    start: v.start === '' ? NaN : Number(v.start),
    end: v.end === '' ? NaN : Number(v.end),
  }
  const excerpt = passage(scope, target)
  const source = scope.sources.find((s) => s.revisionId === v.revision)
  return (
    <form
      className="grid min-w-0 gap-3"
      onSubmit={(e) => {
        e.preventDefault()
        void form.handleSubmit()
      }}
    >
      <fieldset disabled={save.isPending} className="grid min-w-0 gap-3">
        <legend className="mb-2">Duyệt đề xuất</legend>
        <div className="flex flex-wrap gap-4">
          {(['confirm', 'correct', 'reject'] as const).map((choice) => (
            <label key={choice} className="flex items-center gap-2">
              <input
                name="choice"
                type="radio"
                checked={v.choice === choice}
                onChange={() => form.setFieldValue('choice', choice)}
              />
              {labels[choice]}
            </label>
          ))}
        </div>
        {v.choice === 'correct' && (
          <>
            <label>
              Điều kiện
              <select
                className="filter w-full"
                value={v.index}
                onChange={(e) => form.setFieldValue('index', Number(e.target.value))}
              >
                {scope.conditions.map((row, i) => (
                  <option key={`${row.criterionVersionId}:${row.conditionRef}`} value={i}>
                    {row.label}
                  </option>
                ))}
              </select>
            </label>
            <p>{c?.label}</p>
            <label>
              Minh chứng
              <select
                className="filter w-full"
                value={v.revision}
                onChange={(e) => form.setFieldValue('revision', e.target.value)}
              >
                {scope.sources.map((s) => (
                  <option key={s.revisionId} value={s.revisionId}>
                    {s.title} · Bản {s.revisionNo}
                  </option>
                ))}
              </select>
            </label>
            <p className="max-h-48 overflow-auto whitespace-pre-wrap">{source?.text}</p>
            <p>
              Đếm ký tự từ 0, không tính vị trí kết thúc. Tổng cộng{' '}
              {Array.from(source?.text ?? '').length} ký tự.
            </p>
            <div className="grid grid-cols-2 gap-2">
              {(['start', 'end'] as const).map((k) => (
                <label key={k}>
                  {k === 'start' ? 'Bắt đầu' : 'Kết thúc'}
                  <input
                    className="filter w-full"
                    type="number"
                    min="0"
                    required
                    value={v[k]}
                    onChange={(e) => form.setFieldValue(k, e.target.value)}
                  />
                </label>
              ))}
            </div>
            {excerpt ? (
              <blockquote className="whitespace-pre-wrap bg-muted p-3">{excerpt}</blockquote>
            ) : (
              <p role="alert">Chọn đoạn có nội dung trong phạm vi minh chứng.</p>
            )}
          </>
        )}
        {v.choice && (
          <>
            <FormTextField
              label="Lý do (không bắt buộc)"
              value={v.reason}
              onChange={(s) => form.setFieldValue('reason', s)}
            />
            <Button
              className="justify-self-start"
              type="submit"
              disabled={v.choice === 'correct' && !excerpt}
            >
              Lưu quyết định
            </Button>
          </>
        )}
        {error && <p role="alert">{error}</p>}
      </fieldset>
    </form>
  )
}
