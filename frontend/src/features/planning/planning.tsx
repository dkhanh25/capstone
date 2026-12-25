import { useForm, useStore } from '@tanstack/react-form'
import { useQuery } from '@tanstack/react-query'
import { useState } from 'react'
import type { Assessment } from '@/api/generated/uc03-assessments'
import {
  type Gap,
  type PrioritySelected,
  useListAssessmentGaps,
  useSelectAssessmentPriority,
} from '@/api/generated/uc04'
import {
  type Action,
  getListGoalActionsQueryKey,
  listGoalActions,
} from '@/api/generated/uc05-actions'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { useIntent } from '@/lib/use-intent'
import { Draft } from './draft'

const kinds = {
  missing_evidence: 'Thiếu minh chứng',
  conflicting_evidence: 'Minh chứng mâu thuẫn',
  observed_unmet: 'Quan sát chưa đạt',
}
type Choice = { gap: Gap; expected: string | null }

export function Planning({ goalId, item }: { goalId: string; item?: Assessment }) {
  const gaps = useListAssessmentGaps(item?.assessmentId ?? '', {
    query: { enabled: !!item, staleTime: 0, refetchOnWindowFocus: true },
  })
  const plan = useQuery({
    queryKey: [...getListGoalActionsQueryKey(goalId), 'all'],
    staleTime: 0,
    refetchOnWindowFocus: true,
    queryFn: async ({ signal }) => {
      const items: Action[] = []
      let cursor: string | undefined
      let planRevisionId: string | null | undefined
      const seen = new Set<string>()
      do {
        const page = await listGoalActions(goalId, { cursor, limit: 100 }, undefined, signal)
        if (
          page.goalId !== goalId ||
          (planRevisionId !== undefined && planRevisionId !== page.planRevisionId)
        )
          throw Error('Plan changed during pagination')
        planRevisionId = page.planRevisionId
        items.push(...page.items)
        cursor = page.nextCursor ?? undefined
        if (cursor && seen.has(cursor)) throw Error('Repeated cursor')
        if (cursor) seen.add(cursor)
      } while (cursor)
      return { items, planRevisionId }
    },
  })
  const [choice, choose] = useState<Choice>()
  const [selected, setSelected] = useState<PrioritySelected>()
  const [draft, open] = useState<{ selection?: PrioritySelected; base: string | null }>()
  const [message, notify] = useState('')
  const page = gaps.data
  const unavailable =
    gaps.isError || (page && (page.goalId !== goalId || page.assessmentId !== item?.assessmentId))
  function current(gap: Gap) {
    return (
      gap.currentness === 'current' &&
      item?.criteria.some(
        (c) =>
          c.criterionVersionId === gap.basis.criterionVersionId &&
          c.currentness === 'current' &&
          c.conditions.some(
            (r) => r.gapId === gap.basis.gapId && r.conditionRef === gap.basis.conditionRef,
          ),
      )
    )
  }
  async function refresh() {
    await Promise.all([plan.refetch(), ...(item ? [gaps.refetch()] : [])])
  }
  return (
    <section className="grid min-w-0 gap-3 border-t pt-4" aria-label="Ưu tiên và kế hoạch">
      {item && (
        <>
          <h2>Khoảng trống cần cải thiện</h2>
          {unavailable ? (
            <>
              <p role="alert">Không thể đọc các khoảng trống của đánh giá này.</p>
              <Button onClick={() => void gaps.refetch()}>Tải lại khoảng trống</Button>
            </>
          ) : !page ? (
            <p role="status">Đang tải khoảng trống…</p>
          ) : (
            <>
              {!page.items.length && <p>Không có khoảng trống trong phạm vi đánh giá này.</p>}
              {page.items.map((g) => (
                <div className="grid min-w-0 gap-2 rounded-xl border p-4" key={g.basis.gapId}>
                  <h3 className="font-semibold">
                    {g.basis.criterionVersionId} · {g.basis.conditionRef} · {kinds[g.kind]}
                  </h3>
                  <p>Yêu cầu · {g.expectedCondition}</p>
                  <p>Quan sát · {g.observedSupport}</p>
                  {g.citations.map((q) => (
                    <blockquote
                      key={[q.evidenceRevisionId, q.start, q.end].join(':')}
                      className="rounded-lg bg-muted p-3 whitespace-pre-wrap"
                    >
                      {q.excerpt}
                      <footer>
                        {q.evidenceRevisionId} · [{q.start}, {q.end})
                      </footer>
                    </blockquote>
                  ))}
                  {current(g) || choice?.gap.basis.gapId === g.basis.gapId ? (
                    <>
                      {current(g) && <p>Gợi ý · {g.suggestedReason}</p>}
                      {choice?.gap.basis.gapId === g.basis.gapId ? (
                        <Priority
                          choice={choice}
                          obsolete={!current(g)}
                          goalId={goalId}
                          latest={page.currentPriorityId}
                          refresh={refresh}
                          close={() => choose(undefined)}
                          done={(value) => {
                            choose(undefined)
                            setSelected(value)
                            open({ selection: value, base: value.basePlanRevisionId })
                            notify('Đã lưu ưu tiên.')
                            void refresh()
                          }}
                        />
                      ) : (
                        <Button
                          className="justify-self-start"
                          variant="outline"
                          disabled={!!choice || !!draft}
                          onClick={() => choose({ gap: g, expected: page.currentPriorityId })}
                        >
                          Chọn ưu tiên {g.basis.conditionRef}
                        </Button>
                      )}
                    </>
                  ) : (
                    <p>Chỉ xem · Cần đánh giá mới trước khi chọn ưu tiên.</p>
                  )}
                </div>
              ))}
              {page.currentPriorityId && (
                <p>
                  Ưu tiên hiện tại · {page.currentPriorityId}
                  {selected?.priority.id === page.currentPriorityId &&
                    ` · ${selected.priority.reason}`}
                </p>
              )}
            </>
          )}
        </>
      )}
      <h2>Kế hoạch của bạn</h2>
      {message && <p role="status">{message}</p>}
      {plan.isError ? (
        <>
          <p role="alert">Chưa đọc được kế hoạch.</p>
          <Button onClick={() => void plan.refetch()}>Tải lại kế hoạch</Button>
        </>
      ) : plan.data ? (
        <>
          <p>Phiên bản · {plan.data.planRevisionId ?? 'Chưa có kế hoạch'}</p>
          <ol className="grid list-decimal gap-2 pl-5">
            {plan.data.items.map((a) => (
              <li key={a.id}>
                {a.step.task}
                {a.sourcePriority && (
                  <p className="description">
                    Ưu tiên {a.sourcePriority.basis.conditionRef} · {a.sourcePriority.reason}
                  </p>
                )}
              </li>
            ))}
          </ol>
          {!draft && !choice && (
            <div className="flex flex-wrap gap-2">
              <Button
                variant="outline"
                onClick={() => {
                  notify('')
                  open({ base: plan.data.planRevisionId })
                }}
              >
                Thêm bước thủ công
              </Button>
              {selected &&
                selected.priority.id === page?.currentPriorityId &&
                page.items.some(
                  (g) => g.basis.gapId === selected.priority.basis.gapId && current(g),
                ) && (
                  <Button
                    onClick={() => open({ selection: selected, base: plan.data.planRevisionId })}
                  >
                    Soạn từ ưu tiên
                  </Button>
                )}
            </div>
          )}
        </>
      ) : (
        <p role="status">Đang tải kế hoạch…</p>
      )}
      {draft && (
        <Draft
          goalId={goalId}
          initial={draft}
          refresh={refresh}
          latest={plan.isSuccess ? plan.data.planRevisionId : undefined}
          close={(saved) => {
            open(undefined)
            notify(saved ? `Đã thêm bước · ${saved}` : 'Đã bỏ bản nháp.')
          }}
        />
      )}
    </section>
  )
}
function Priority({
  goalId,
  choice,
  obsolete,
  latest,
  refresh,
  close,
  done,
}: {
  goalId: string
  obsolete: boolean
  choice: Choice
  latest: string | null
  refresh: () => Promise<void>
  close: () => void
  done: (p: PrioritySelected) => void
}) {
  const mutation = useSelectAssessmentPriority()
  const intent = useIntent()
  const [expected, setExpected] = useState(choice.expected)
  const form = useForm({
    defaultValues: { reason: choice.gap.suggestedReason },
    onSubmit: ({ value }) => {
      const data = {
        gapId: choice.gap.basis.gapId,
        expectedPriorityId: expected,
        reason: value.reason.trim(),
      }
      if (!obsolete && expected === latest && data.reason)
        mutation.mutate(
          { id: goalId, data, headers: { 'Idempotency-Key': intent.key(data) } },
          {
            onSuccess: done,
            onError: (err) => {
              if (err.response?.status === 409) void refresh()
            },
          },
        )
    },
  })
  const reason = useStore(form.store, (s) => s.values.reason)
  return (
    <form
      className="grid gap-2"
      onSubmit={(e) => {
        e.preventDefault()
        void form.handleSubmit()
      }}
    >
      <FormTextField
        label="Lý do ưu tiên"
        value={reason}
        multiline
        onChange={(v) => form.setFieldValue('reason', v)}
      />
      {obsolete ? (
        <p role="alert">Đánh giá đã thay đổi. Hãy xem lại trước khi chọn ưu tiên.</p>
      ) : expected !== latest ? (
        <>
          <p role="alert">Ưu tiên đã thay đổi. Kiểm tra trước khi thay thế.</p>
          <Button
            type="button"
            variant="outline"
            onClick={() => {
              setExpected(latest)
              mutation.reset()
            }}
          >
            Dùng ưu tiên mới làm mốc
          </Button>
        </>
      ) : (
        mutation.isError && <p role="alert">Chưa lưu được ưu tiên. Kiểm tra dữ liệu và thử lại.</p>
      )}
      <div className="flex flex-wrap gap-2">
        <Button
          type="submit"
          disabled={obsolete || expected !== latest || mutation.isPending || !reason.trim()}
        >
          Lưu ưu tiên
        </Button>
        <Button variant="outline" disabled={mutation.isPending} type="button" onClick={close}>
          Đóng
        </Button>
      </div>
    </form>
  )
}
