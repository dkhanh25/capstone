import { useStore } from '@tanstack/react-form'
import { useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { responseHeaders } from '@/api'
import {
  type Goal,
  getGetGoalQueryKey,
  getListGoalsQueryKey,
  type UpdateGoal,
  useGetGoal,
  useUpdateGoal,
} from '@/api/generated/uc01-goals'
import { getListPublishedCriteriaQueryKey } from '@/api/generated/uc07-catalog'
import { Button } from '@/components/ui'
import { ModalBody, ModalContent, ModalFooter } from '@/components/ui/modal'
import { Sheet } from '@/components/ui/sheet'
import { mergePins, samePins, selections } from './criteria'
import { CriteriaPicker } from './criteria-picker'
import { type GoalValues, toDraft, toValues, useGoalForm } from './use-goal-form'

const fields = [
  ['title', 'Tên mục tiêu'],
  ['skillContext', 'Bối cảnh'],
  ['minutesPerSession', 'Số phút'],
] as const

function changes(base: Goal, values: GoalValues): UpdateGoal | undefined {
  const { title, skillContext, minutesPerSession } = values
  const timeChanged = base.minutesPerSession !== minutesPerSession
  const contextChanged = base.skillContext !== skillContext
  const time = timeChanged ? { minutesPerSession } : {}
  if (base.title !== title) return { title, ...(contextChanged ? { skillContext } : {}), ...time }
  if (contextChanged) return { skillContext, ...time }
  if (timeChanged) return { minutesPerSession }
}
export function EditGoalSheet({
  initial,
  close,
}: {
  initial: Goal
  close: (saved?: Goal) => void
}) {
  const client = useQueryClient()
  // Only explicit conflict resolution may advance the draft's If-Match.
  const [base, setBase] = useState(initial)
  const [latest, setLatest] = useState<Goal>()
  const [pins, setPins] = useState(initial.criteria)
  const criteriaChanged = !samePins(base.criteria, pins)
  const targetsChanged = !samePins(
    base.criteria.filter((c) => c.role === 'target'),
    pins.filter((c) => c.role === 'target'),
  )
  const tag = responseHeaders(base)?.etag
  const update = useUpdateGoal()
  const current = useGetGoal(initial.id, { query: { enabled: false, structuralSharing: false } })
  const problem = update.error?.response?.data
  const conflict = problem?.status === 412
  const denied =
    [401, 403, 404].includes(problem?.status ?? 0) ||
    [401, 403, 404].includes(current.error?.response?.status ?? 0)
  async function compare() {
    const result = await current.refetch()
    if (result.isSuccess && result.data && responseHeaders(result.data)?.etag)
      setLatest(result.data)
  }
  const { form, pending, inputs, formProps, advanced, show } = useGoalForm({
    initial,
    problem,
    clearError: () => {
      if (update.isError && !conflict && !denied) update.reset()
    },
    save: async (values) => {
      const edits = changes(base, values)
      const data: UpdateGoal | undefined = criteriaChanged
        ? { ...edits, criteria: selections(pins) }
        : edits
      if (conflict || denied || typeof tag !== 'string' || !data) return
      const saved = await update
        .mutateAsync({ id: base.id, data, headers: { 'If-Match': tag } })
        .catch(async (error) => {
          if (error.response?.data?.code === 'criterion_retired')
            void client.invalidateQueries({ queryKey: getListPublishedCriteriaQueryKey() })
          if (error.response?.status === 412) await compare()
          return null
        })
      if (!saved) return
      const key = getGetGoalQueryKey(saved.id)
      await client.cancelQueries({ queryKey: key })
      client.setQueryData(key, saved)
      close(saved)
      void client.invalidateQueries({ queryKey: getListGoalsQueryKey() })
    },
  })
  const draft = useStore(form.store, (state) => state.values)
  const patch = changes(base, toValues(draft)) ?? {}
  const modified = fields.filter(([key]) => key in patch)
  function resolve(server: Goal, keepEdits: boolean) {
    const next = toDraft(server)
    if (keepEdits) for (const [key] of modified) next[key] = draft[key]
    form.reset(next, { keepDefaultValues: true })
    setPins(keepEdits ? mergePins(base.criteria, pins, server.criteria) : server.criteria)
    setBase(server)
    setLatest(undefined)
    update.reset()
  }
  function cancel() {
    if (form.state.isSubmitting) return
    close()
    if (conflict || base !== initial || denied)
      void client.invalidateQueries({ queryKey: getListGoalsQueryKey() })
  }
  return (
    <Sheet
      open
      onOpenChange={(open) => {
        if (!open) cancel()
      }}
    >
      <ModalContent
        title="Chỉnh sửa mục tiêu"
        description="Khi lưu, bản trước vẫn được giữ lại."
        onInteractOutside={(e) => e.preventDefault()}
        onEscapeKeyDown={(e) => {
          if (modified.length || criteriaChanged) e.preventDefault()
        }}
      >
        {denied ? (
          <ModalBody>
            <p role="alert">Không thể truy cập mục tiêu này.</p>
          </ModalBody>
        ) : (
          <form {...formProps} className="flex min-h-0 flex-1 flex-col">
            <ModalBody>
              {inputs}
              {!advanced && (
                <p className="rounded-lg border bg-muted p-4 text-[13px] leading-relaxed text-muted-foreground">
                  Đổi tên hiển thị sẽ giữ lại lịch sử của mục tiêu.
                </p>
              )}
              {advanced && (
                <CriteriaPicker
                  pins={pins}
                  disabled={pending}
                  change={(next) => {
                    setPins(next)
                    if (!conflict) update.reset()
                  }}
                />
              )}
              {conflict ? (
                <div className="grid gap-3 rounded-lg border bg-muted p-4 text-sm [overflow-wrap:anywhere]">
                  <p role="alert" className="font-semibold">
                    Mục tiêu đã thay đổi. Bản nháp của bạn vẫn ở trên.
                  </p>
                  {latest ? (
                    <>
                      <strong>Bản mới nhất · {latest.revisionNo}</strong>
                      <dl className="grid gap-2">
                        {fields.map(([key, label]) => (
                          <div key={key}>
                            <dt className="text-muted-foreground">{label}</dt>
                            <dd>{latest[key] ?? 'Chưa xác định'}</dd>
                          </div>
                        ))}
                        <div>
                          <dt className="text-muted-foreground">Tiêu chí</dt>
                          <dd>
                            {latest.criteria.length
                              ? latest.criteria.map((pin) => (
                                  <p key={pin.criterionVersionId}>
                                    {pin.title ?? 'Nội dung không còn khả dụng'} ·{' '}
                                    {pin.scope === 'personal' ? 'Cá nhân' : 'Bộ chung'} ·{' '}
                                    {pin.versionLabel} ·{' '}
                                    {pin.role === 'target' ? 'Mục tiêu chính' : 'Khám phá'}
                                  </p>
                                ))
                              : 'Chưa có tiêu chí'}
                          </dd>
                        </div>
                      </dl>
                      <p>
                        Chỉ giữ các trường bạn đã sửa. Các trường còn lại sẽ lấy theo bản mới nhất.
                        Kiểm tra lại trước khi lưu.
                      </p>
                      <Button type="button" onClick={() => resolve(latest, true)}>
                        Giữ phần tôi đã sửa
                      </Button>
                      <Button
                        type="button"
                        variant="outline"
                        onClick={() => resolve(latest, false)}
                      >
                        Dùng bản mới nhất
                      </Button>
                    </>
                  ) : current.isFetching ? (
                    <span role="status">Đang tải bản mới nhất…</span>
                  ) : (
                    <Button type="button" onClick={() => void compare()}>
                      Tải lại bản mới nhất
                    </Button>
                  )}
                </div>
              ) : (
                <>
                  {advanced && (modified.length > 0 || criteriaChanged) && (
                    <div className="grid gap-2 rounded-lg bg-muted p-4 text-sm" aria-live="polite">
                      <strong>
                        Thay đổi ·{' '}
                        {[
                          ...modified.map(([, label]) => label),
                          ...(criteriaChanged ? ['Tiêu chí'] : []),
                        ].join(', ')}
                      </strong>
                      {targetsChanged && (
                        <p>Đổi tiêu chí chính sẽ khiến các đánh giá liên quan cần được xem lại.</p>
                      )}
                      {'skillContext' in patch && (
                        <p>Đổi bối cảnh sẽ khiến các đánh giá liên quan cần được xem lại.</p>
                      )}
                      {'minutesPerSession' in patch && (
                        <p>Các bước hiện tại vẫn được giữ nguyên khi đổi thời lượng.</p>
                      )}
                    </div>
                  )}
                  {update.isError && (
                    <p role="alert" className="text-destructive">
                      {problem?.status === 422
                        ? 'Kiểm tra lại thông tin mục tiêu.'
                        : problem?.status === 409
                          ? 'Phiên bản đã ngừng cho chọn mới. Hãy đổi phiên bản hoặc bỏ tiêu chí.'
                          : 'Chưa xác nhận được thay đổi. Bạn có thể thử lưu lại.'}
                    </p>
                  )}
                </>
              )}
            </ModalBody>
            <ModalFooter>
              <Button type="button" variant="outline" disabled={pending} onClick={cancel}>
                Hủy
              </Button>
              {advanced ? (
                <Button
                  type="submit"
                  disabled={pending || conflict || (!modified.length && !criteriaChanged)}
                >
                  {pending ? 'Đang lưu…' : 'Lưu thay đổi'}
                </Button>
              ) : (
                <Button
                  key="choose-criteria"
                  type="button"
                  onClick={(event) => {
                    event.preventDefault()
                    show(true)
                  }}
                >
                  Chọn tiêu chí
                </Button>
              )}
            </ModalFooter>
          </form>
        )}
      </ModalContent>
    </Sheet>
  )
}
