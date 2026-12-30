import { useForm, useStore } from '@tanstack/react-form'
import { useQueryClient } from '@tanstack/react-query'
import { Link } from '@tanstack/react-router'
import { useState } from 'react'
import type { Goal } from '@/api/generated/uc01-goals'
import { getGetGoalQueryKey, getListGoalsQueryKey } from '@/api/generated/uc01-goals'
import type { Assessment } from '@/api/generated/uc03-assessments'
import {
  type Gap,
  type PrioritySelected,
  useGetPriorityOrder,
  useListAssessmentGaps,
  useSelectAssessmentPriority,
} from '@/api/generated/uc04'
import { getListGoalActionsQueryKey } from '@/api/generated/uc05-actions'
import { Facts, Status } from '@/components/common'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { useConditionNames } from '@/features/criteria/condition-names'
import { useRevisionNames } from '@/features/evidence/revision-names'
import { useIntent } from '@/lib/use-intent'
import { Draft } from './draft'
import { NextStep } from './next-step'
import { usePlan } from './use-plan'

const kinds = {
  missing_evidence: 'Thiếu minh chứng',
  conflicting_evidence: 'Minh chứng mâu thuẫn',
  observed_unmet: 'Quan sát chưa đạt',
}
type Choice = { gap: Gap; expected: string | null }

type PlanningProps = { goalId: string; item?: Assessment; goal?: Goal; focusGap?: string }
export function Planning(props: PlanningProps) {
  return (
    <Workspace
      key={JSON.stringify([props.goalId, props.item?.assessmentId, props.focusGap])}
      {...props}
    />
  )
}
function Workspace({
  goalId,
  item,
  goal,
  focusGap,
}: {
  goalId: string
  item?: Assessment
  goal?: Goal
  focusGap?: string
}) {
  const gaps = useListAssessmentGaps(item?.assessmentId ?? '', {
    query: { enabled: !!item, staleTime: 0, refetchOnWindowFocus: true },
  })
  const client = useQueryClient()
  const order = useGetPriorityOrder(goalId, {
    query: { enabled: !!goal, staleTime: 0, refetchOnWindowFocus: true },
  })
  const plan = usePlan(goalId, true)
  const [choice, choose] = useState<Choice>()

  const [draft, open] = useState<{ selection?: PrioritySelected; base: string | null }>()
  const [message, notify] = useState('')
  const page = gaps.data
  const nameOf = useConditionNames(goal)
  const evidenceName = useRevisionNames(
    goalId,
    page?.items.flatMap((g) => g.citations.map((q) => q.evidenceRevisionId)) ?? [],
  )
  const ranked = order.data?.goalId === goalId ? order.data.items[0] : undefined
  const active = !item || ranked?.id === page?.currentPriorityId ? ranked : undefined
  const [review, hold] = useState<typeof ranked>()
  const priority = review ?? active
  const unavailable =
    gaps.isError || (page && (page.goalId !== goalId || page.assessmentId !== item?.assessmentId))
  function current(gap: Gap) {
    return (
      item?.goalRevisionId === goal?.revisionId &&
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
    await Promise.all([
      client.invalidateQueries({ queryKey: getListGoalActionsQueryKey(goalId) }),
      client.invalidateQueries({ queryKey: getGetGoalQueryKey(goalId) }),
      client.invalidateQueries({ queryKey: getListGoalsQueryKey() }),
      ...(goal ? [order.refetch()] : []),
      ...(item ? [gaps.refetch()] : []),
    ])
  }
  return (
    <section className="grid min-w-0 gap-4 border-t pt-6" aria-label="Ưu tiên và kế hoạch">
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
              {focusGap && !page.items.some((g) => g.basis.gapId === focusGap) && (
                <p>Khoảng trống này không còn khả dụng.</p>
              )}
              {page.items
                .filter((g) => !focusGap || g.basis.gapId === focusGap)
                .map((g) => (
                  <div className="grid min-w-0 gap-2 rounded-xl border p-4" key={g.basis.gapId}>
                    <div className="flex flex-wrap items-start justify-between gap-2">
                      <h3 className="min-w-0 flex-1 basis-60 text-base font-semibold">
                        {nameOf(g.basis.criterionVersionId, g.basis.conditionRef)}
                      </h3>
                      <Status tone="warn">{kinds[g.kind]}</Status>
                    </div>
                    <Facts
                      items={[
                        ['Cần có', g.expectedCondition],
                        ['Hiện tại', g.observedSupport],
                      ]}
                    />
                    {g.citations.map((q) => (
                      <blockquote
                        key={[q.evidenceRevisionId, q.start, q.end].join(':')}
                        className="quote"
                      >
                        {q.excerpt}
                        <footer className="description">
                          Trích từ {evidenceName(q.evidenceRevisionId)} · [{q.start}, {q.end}]
                        </footer>
                      </blockquote>
                    ))}
                    {current(g) || choice?.gap.basis.gapId === g.basis.gapId ? (
                      <>
                        {current(g) && <p className="description">Gợi ý · {g.suggestedReason}</p>}
                        {choice?.gap.basis.gapId === g.basis.gapId ? (
                          <Priority
                            choice={choice}
                            obsolete={!current(g)}
                            goalId={goalId}
                            latest={page.currentPriorityId}
                            refresh={refresh}
                            close={() => choose(undefined)}
                            done={() => {
                              choose(undefined)
                              notify('Đã lưu ưu tiên.')
                              void refresh()
                            }}
                          />
                        ) : (
                          <Button
                            className="justify-self-start"
                            variant="outline"
                            aria-label={`Chọn làm ưu tiên: ${g.basis.conditionRef}`}
                            disabled={!!choice || !!draft || !!review}
                            onClick={() => choose({ gap: g, expected: page.currentPriorityId })}
                          >
                            Chọn làm ưu tiên
                          </Button>
                        )}
                      </>
                    ) : (
                      <p className="text-muted-foreground">
                        Kết quả này đã cũ. Hãy đánh giá lại rồi chọn ưu tiên.
                      </p>
                    )}
                  </div>
                ))}
            </>
          )}
        </>
      )}
      {message && <p role="status">{message}</p>}
      <h2 className={item && 'mt-4'}>Kế hoạch của bạn</h2>
      {plan.isError ? (
        <>
          <p role="alert">Chưa đọc được kế hoạch.</p>
          <Button onClick={() => void plan.refetch()}>Tải lại kế hoạch</Button>
        </>
      ) : plan.data ? (
        <>
          {goal &&
            priority &&
            !draft &&
            !choice &&
            (review || !unavailable) &&
            (!focusGap || focusGap === priority.basis.gapId) && (
              <NextStep
                key={priority.id}
                onReview={(keep) => hold(keep ? priority : undefined)}
                title={nameOf(priority.basis.criterionVersionId, priority.basis.conditionRef)}
                context={{
                  goalId,
                  revision: goal.revisionId,
                  priority,
                  base: plan.data.planRevisionId,
                }}
                obsolete={
                  !!unavailable ||
                  active?.id !== priority.id ||
                  order.isError ||
                  priority.currentness !== 'current' ||
                  (!!item &&
                    !page?.items.some((g) => g.basis.gapId === priority.basis.gapId && current(g)))
                }
                latest={plan.data.planRevisionId}
                refresh={refresh}
                manual={() => {
                  hold(undefined)
                  notify('')
                  open({
                    selection: { goalId, priority, basePlanRevisionId: plan.data.planRevisionId },
                    base: plan.data.planRevisionId,
                  })
                }}
              />
            )}
          {priority && (draft || (focusGap && priority.basis.gapId !== focusGap)) && (
            <p>
              <strong>Ưu tiên hiện tại:</strong> {priority.reason}
            </p>
          )}
          {order.isError && (
            <Button variant="outline" onClick={() => void order.refetch()}>
              Tải lại ưu tiên
            </Button>
          )}
          {!plan.data.items.length && <p>Chưa có bước nào.</p>}
          <ol className="grid list-decimal gap-2 pl-5">
            {plan.data.items.map((a) => (
              <li key={a.id} className="min-w-0">
                <Link
                  to="/plan"
                  search={{ goalId, stepId: a.id }}
                  title={a.step.task}
                  className="line-clamp-2 [overflow-wrap:anywhere] hover:underline"
                >
                  {a.step.task}
                </Link>
                {a.sourcePriority && (
                  <p className="description">
                    Cho ưu tiên {a.sourcePriority.basis.conditionRef}: {a.sourcePriority.reason}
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
                Thêm bước
              </Button>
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
            notify(saved ? `Đã thêm bước “${saved}”` : 'Đã bỏ bản nháp.')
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
          Hủy
        </Button>
      </div>
    </form>
  )
}
