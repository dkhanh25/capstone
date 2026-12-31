import { useQueryClient } from '@tanstack/react-query'
import { addDays, format, startOfDay } from 'date-fns'
import { useEffect, useState } from 'react'
import { responseHeaders } from '@/api'
import { useGetGoal } from '@/api/generated/uc01-goals'
import {
  type Checkpoint,
  getListCheckpointsQueryKey,
  useListCheckpoints,
} from '@/api/generated/uc08a-checkpoints'
import {
  getGetReminderQueryKey,
  getListReminderDeliveriesQueryKey,
  type Reminder,
  type SaveReminder,
  useGetReminder,
  useListReminderDeliveries,
  useSaveReminder,
} from '@/api/generated/uc08a-reminders'
import { env } from '@/app/config'
import { PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button, Input } from '@/components/ui'
import { GoalSwitcher } from '@/features/goals'
import { useWorkspace } from '@/stores'

const states = { enabled: 'Đang bật', paused: 'Đã tạm dừng', disabled: 'Chưa đặt lịch' }
const delivery = {
  pending: 'Đang chờ',
  submitted: 'Nhà cung cấp đã tiếp nhận',
  failed: 'Gửi thất bại',
  unknown: 'Chưa rõ kết quả, không tự gửi lại',
  suppressed: 'Đã ngừng gửi',
}
const stamp = (date: string, zone?: string) =>
  new Date(date).toLocaleString('vi-VN', { dateStyle: 'short', timeStyle: 'short', timeZone: zone })

export function SchedulePage({ goalId, day }: { goalId?: string; day?: string }) {
  return (
    <>
      <PageHeader title="Lịch rà soát" />
      <div className="grid min-w-0 items-start gap-5 xl:grid-cols-2">
        {goalId ? (
          <Settings id={goalId} day={day} />
        ) : (
          <div className="panel">
            <a className="underline" href="/goals">
              Chọn mục tiêu để đặt lịch
            </a>
          </div>
        )}
        <Checkpoints />
      </div>
    </>
  )
}

function Settings({ id, day }: { id: string; day?: string }) {
  const [prefill, setPrefill] = useState(day)
  const goal = useGetGoal(id)
  const reminder = useGetReminder(id, {
    query: { enabled: goal.isSuccess, structuralSharing: false },
  })
  const select = useWorkspace((s) => s.select)
  const [notice, setNotice] = useState('')
  useEffect(() => {
    select(goal.data?.id)
    return () => select()
  }, [goal.data?.id, select])
  if (goal.isError || reminder.isError)
    return <ErrorState retry={() => void (goal.isError ? goal : reminder).refetch()} />
  if (!goal.data || !reminder.data) return <LoadingState />
  const r = reminder.data
  return (
    <section className="panel grid gap-5">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h2>{goal.data.title}</h2>
        <GoalSwitcher goalId={id} path="/schedule" />
      </div>
      <p>
        {states[r.state]}
        {r.dueAt &&
          r.timezone &&
          r.state !== 'disabled' &&
          `, ${stamp(r.dueAt, r.timezone)} (${r.timezone})`}
      </p>
      {notice && <p role="status">{notice}</p>}
      {goal.data.state === 'active' ? (
        <Editor
          key={r.scheduleVersion}
          day={prefill}
          clearPrefill={() => setPrefill(undefined)}
          value={r}
          notify={setNotice}
          reload={() => void reminder.refetch()}
        />
      ) : (
        <a className="underline" href={`/goals?goalId=${id}`}>
          Mở lại hoặc tiếp tục mục tiêu để đặt lịch.
        </a>
      )}
      {r.scheduleVersion > 0 && <Deliveries key={`delivery-${r.scheduleVersion}`} id={r.id} />}
    </section>
  )
}

function Editor({
  clearPrefill,
  day,
  value,
  notify,
  reload,
}: {
  clearPrefill: () => void
  day?: string
  value: Reminder
  notify: (s: string) => void
  reload: () => void
}) {
  const [time, setTime] = useState(() => {
    if (!day) return value.localDueAt?.slice(0, 16) ?? ''
    return `${day}T${value.localDueAt?.slice(11, 16) ?? '20:00'}`
  })
  const [zone, setZone] = useState(() => {
    // Calendar dates are local to the browser. Direct edits keep the saved zone.
    if (!day && value.timezone) return value.timezone
    return Intl.DateTimeFormat().resolvedOptions().timeZone
  })
  const [email, setEmail] = useState(value.emailOptIn)
  const [confirm, ask] = useState(false)
  const client = useQueryClient()
  const save = useSaveReminder()
  const tag = responseHeaders(value)?.etag
  const status = save.error?.response?.status
  const badZone = save.error?.response?.data.errors?.[0]?.pointer === '/timezone'
  const stale = status === 412 || typeof tag !== 'string'
  function change() {
    ask(false)
    notify('')
    if (!stale) save.reset()
  }
  function submit(state: Reminder['state']) {
    if (save.isPending || stale) return
    if (state === 'enabled' && email && !confirm) {
      ask(true)
      return
    }
    const data: SaveReminder =
      state === 'enabled'
        ? {
            state,
            localDueAt: time.length === 16 ? `${time}:00` : time,
            timezone: zone.trim(),
            emailOptIn: email,
          }
        : {
            state,
            localDueAt: state === 'paused' ? value.localDueAt : null,
            timezone: state === 'paused' ? value.timezone : null,
            emailOptIn: state === 'paused' && value.emailOptIn,
          }
    notify('')
    save.mutate(
      { id: value.goalId, data, headers: { 'If-Match': tag } },
      {
        onSuccess: async () => {
          clearPrefill()
          notify(
            state === 'enabled'
              ? 'Đã lưu lịch.'
              : state === 'paused'
                ? 'Đã tạm dừng nhắc.'
                : 'Đã gỡ lịch.',
          )
          await Promise.all([
            client.invalidateQueries({ queryKey: getGetReminderQueryKey(value.goalId) }),
            client.invalidateQueries({ queryKey: getListReminderDeliveriesQueryKey(value.id) }),
            client.invalidateQueries({ queryKey: getListCheckpointsQueryKey() }),
          ])
        },
      },
    )
  }
  return (
    <form
      className="grid min-w-0 gap-4"
      onSubmit={(e) => {
        e.preventDefault()
        submit('enabled')
      }}
    >
      <fieldset disabled={save.isPending || stale} className="grid min-w-0 gap-4" onChange={change}>
        <label htmlFor="due" className="grid min-w-0 gap-2 font-medium">
          Ngày và giờ rà soát
          <Input
            required
            type="datetime-local"
            id="due"
            value={time}
            onChange={(e) => setTime(e.target.value)}
            aria-invalid={status === 422 && !badZone}
          />
        </label>
        <label htmlFor="zone" className="grid gap-2 font-medium">
          Múi giờ
          <Input
            required
            list="zones"
            id="zone"
            value={zone}
            onChange={(e) => setZone(e.target.value)}
            aria-invalid={status === 422 && badZone}
          />
        </label>
        <datalist id="zones">
          {[...new Set(['UTC', 'Asia/Ho_Chi_Minh', ...Intl.supportedValuesOf('timeZone')])].map(
            (z) => (
              <option key={z} value={z} />
            ),
          )}
        </datalist>
        <label className="flex min-h-11 items-center gap-3">
          <input type="checkbox" checked={email} onChange={(e) => setEmail(e.target.checked)} />
          Nhắc thêm qua email
        </label>
        {confirm && (
          <p role="status">
            Xác nhận gửi email vào {time.replace('T', ' ')} ({zone}).
          </p>
        )}
        <div className="flex flex-wrap gap-2">
          <Button type="submit">{confirm ? 'Xác nhận gửi email' : 'Lưu lịch'}</Button>
          {confirm ? (
            <Button type="button" variant="outline" onClick={() => ask(false)}>
              Quay lại
            </Button>
          ) : (
            <>
              <Button
                type="button"
                variant="outline"
                onClick={() => {
                  change()
                  setTime(format(addDays(new Date(), 1), "yyyy-MM-dd'T'HH:mm"))
                  setZone(Intl.DateTimeFormat().resolvedOptions().timeZone)
                }}
              >
                Chọn giờ này ngày mai
              </Button>
              {value.state === 'enabled' && (
                <Button variant="outline" type="button" onClick={() => submit('paused')}>
                  Tạm dừng nhắc
                </Button>
              )}
              {value.state !== 'disabled' && (
                <Button variant="outline" type="button" onClick={() => submit('disabled')}>
                  Gỡ lịch
                </Button>
              )}
            </>
          )}
        </div>
      </fieldset>
      {stale ? (
        <div role="alert">
          Lịch có thể đã thay đổi.{' '}
          <button
            className="underline"
            type="button"
            onClick={() => {
              save.reset()
              reload()
            }}
          >
            Tải lại lịch
          </button>
        </div>
      ) : (
        save.isError && (
          <p role="alert">
            {status === 422
              ? badZone
                ? 'Chọn múi giờ hợp lệ.'
                : 'Chọn thời điểm hợp lệ trong tương lai.'
              : 'Chưa xác nhận được thay đổi. Hãy kiểm tra lại lịch trước khi thử lại.'}
          </p>
        )
      )}
    </form>
  )
}

function Deliveries({ id }: { id: string }) {
  const [cursor, set] = useState<string>()
  const list = useListReminderDeliveries(id, { cursor, limit: 5 })
  if (list.isError) return <ErrorState retry={() => void list.refetch()} />
  if (!list.data) return <LoadingState />
  return (
    <div className="grid gap-2 border-t pt-4">
      <h3 className="font-semibold">Trạng thái email</h3>
      {list.data.items.length === 0 && <p>Chưa có email nhắc.</p>}
      {list.data.items.map((d) => (
        <p key={d.id}>
          {stamp(d.dueAt)}: {delivery[d.state]}
        </p>
      ))}
      {cursor && (
        <button type="button" onClick={() => set(undefined)}>
          Trang đầu
        </button>
      )}
      {list.data.nextCursor && (
        <button type="button" onClick={() => set(list.data.nextCursor ?? undefined)}>
          Tiếp theo
        </button>
      )}
    </div>
  )
}

function Checkpoints() {
  const [cursor, set] = useState<string>()
  const [now] = useState(() => startOfDay(new Date()))
  const list = useListCheckpoints(
    { from: addDays(now, -30).toISOString(), to: addDays(now, 31).toISOString(), cursor, limit: 5 },
    { query: { refetchOnWindowFocus: true, staleTime: 0 } },
  )
  if (list.isError) return <ErrorState retry={() => void list.refetch()} />
  if (!list.data) return <LoadingState />
  return (
    <section className="panel grid gap-3">
      <h2>Mốc rà soát</h2>
      <p className="text-muted-foreground">30 ngày qua và 30 ngày tới</p>
      {!list.data.items.length && <p>Chưa có lịch trong khoảng này.</p>}
      {list.data.items.map((item) => (
        <CheckpointLink key={item.reminderId} item={item} />
      ))}
      {cursor && (
        <Button variant="outline" onClick={() => set(undefined)}>
          Trang đầu
        </Button>
      )}
      {list.data.nextCursor && (
        <Button onClick={() => set(list.data.nextCursor ?? undefined)}>Tiếp theo</Button>
      )}
    </section>
  )
}
function CheckpointLink({ item }: { item: Checkpoint }) {
  const goal = useGetGoal(item.goalId)
  if (!goal.isSuccess || goal.data.state !== 'active')
    return <p>{goal.isPending ? 'Đang kiểm tra…' : 'Mục tiêu không khả dụng.'}</p>
  const page = env.VITE_ENABLE_REVIEWS === 'true' ? '/history' : '/today'
  return (
    <a className="grid gap-1 border-t py-3 hover:underline" href={`${page}?goalId=${item.goalId}`}>
      <strong>{goal.data.title}</strong>
      <span>
        {item.state === 'due' ? 'Đến hạn' : 'Sắp tới'}: {stamp(item.dueAt, item.timezone)} (
        {item.timezone})
      </span>
    </a>
  )
}
