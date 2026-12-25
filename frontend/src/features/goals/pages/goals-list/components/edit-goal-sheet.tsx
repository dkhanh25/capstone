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
import { Button } from '@/components/ui'
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
} from '@/components/ui/sheet'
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
  const { form, pending, inputs, formProps } = useGoalForm({
    initial,
    problem,
    clearError: () => {
      if (update.isError && !conflict && !denied) update.reset()
    },
    save: async (values) => {
      const data = changes(base, values)
      if (conflict || denied || typeof tag !== 'string' || !data) return
      const saved = await update
        .mutateAsync({ id: base.id, data, headers: { 'If-Match': tag } })
        .catch(async (error) => {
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
      <SheetContent
        showCloseButton={false}
        className="w-full overflow-y-auto p-5 sm:max-w-md sm:p-7"
        onInteractOutside={(e) => e.preventDefault()}
      >
        <SheetHeader className="gap-2 p-0">
          <SheetTitle className="text-xl">Chỉnh sửa mục tiêu</SheetTitle>
          <SheetDescription>
            Bản sửa đổi {base.revisionNo} · Khi lưu, hệ thống tạo bản mới và giữ lại bản trước.
          </SheetDescription>
        </SheetHeader>
        {denied ? (
          <div role="alert">
            Không thể truy cập mục tiêu này. <Button onClick={cancel}>Đóng</Button>
          </div>
        ) : (
          <form {...formProps} className="grid gap-5 pt-2">
            {inputs}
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
                    </dl>
                    <p>
                      Chỉ giữ các trường bạn đã sửa. Các trường còn lại sẽ lấy theo bản mới nhất.
                      Kiểm tra lại trước khi lưu.
                    </p>
                    <Button type="button" onClick={() => resolve(latest, true)}>
                      Giữ phần tôi đã sửa
                    </Button>
                    <Button type="button" variant="outline" onClick={() => resolve(latest, false)}>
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
                {modified.length > 0 && (
                  <div className="grid gap-2 rounded-lg bg-muted p-4 text-sm" aria-live="polite">
                    <strong>Thay đổi · {[...modified.map(([, label]) => label)].join(', ')}</strong>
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
            <div className="flex flex-wrap justify-end gap-2 border-t pt-4">
              <Button type="button" variant="outline" disabled={pending} onClick={cancel}>
                Hủy
              </Button>
              <Button type="submit" disabled={pending || conflict || !modified.length}>
                {pending ? 'Đang lưu…' : 'Lưu thay đổi'}
              </Button>
            </div>
          </form>
        )}
      </SheetContent>
    </Sheet>
  )
}
