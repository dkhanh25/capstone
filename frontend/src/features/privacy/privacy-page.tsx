import { isAxiosError } from 'axios'
import { useState } from 'react'
import { useGetGoal } from '@/api/generated/uc01-goals'
import {
  type CreateExport,
  createExport,
  downloadExport,
  useGetExport,
} from '@/api/generated/uc09-exports'
import { PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
import { GoalSwitcher } from '@/features/goals'
import { useIntent } from '@/lib/use-intent'
import { DeleteData } from './deletion'

export function PrivacyPage({ goalId }: { goalId?: string }) {
  const goal = useGetGoal(goalId ?? '', { query: { enabled: !!goalId } })
  const [selected, set] = useState(Boolean(goalId))
  const target = selected && goal.isSuccess ? goal.data : undefined
  return (
    <>
      <PageHeader title="Dữ liệu cá nhân" />
      <div className="grid max-w-3xl gap-5 [overflow-wrap:anywhere]">
        <section className="panel grid gap-3">
          <h2>Phạm vi dữ liệu</h2>
          <div className="flex flex-wrap items-center gap-3">
            <label className="flex min-h-11 items-center gap-2">
              <input type="radio" name="scope" checked={!selected} onChange={() => set(false)} />
              Toàn bộ tài khoản
            </label>
            {goal.isSuccess && (
              <label className="flex min-h-11 min-w-0 items-center gap-2">
                <input type="radio" name="scope" checked={selected} onChange={() => set(true)} />
                Mục tiêu “{goal.data.title}”
              </label>
            )}
            <GoalSwitcher path="/privacy" goalId={goalId ?? ''} />
          </div>
          {goalId && goal.isError && <p role="alert">Mục tiêu này không khả dụng.</p>}
        </section>
        {(!selected || target) && (
          <div className="grid gap-5" key={target?.id ?? 'all'}>
            <ExportData
              scope={target ? { scope: 'goal', goalId: target.id } : { scope: 'account' }}
            />
            <section className="panel grid justify-items-start gap-3">
              <h2>Xóa dữ liệu</h2>
              <p>Bạn sẽ thấy danh sách dữ liệu bị ảnh hưởng trước khi xác nhận.</p>
              <DeleteData
                target={target ? { scope: 'goal', targetId: target.id } : { scope: 'account' }}
                label={target ? target.title : 'Toàn bộ tài khoản'}
              />
            </section>
          </div>
        )}
      </div>
    </>
  )
}

function ExportData({ scope }: { scope: CreateExport }) {
  const intent = useIntent()
  const [id, setId] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const query = useGetExport(id, {
    query: {
      enabled: !!id,
      refetchInterval: (q) =>
        q.state.status === 'error' || q.state.data?.state !== 'pending' ? false : 2000,
    },
  })
  const file = query.data
  async function run(download: boolean) {
    if (busy) return
    setBusy(true)
    setError('')
    try {
      if (!download) {
        const created = await createExport(scope, { 'Idempotency-Key': intent.key(scope) })
        intent.clear()
        setId(created.id)
      } else {
        const data = await downloadExport(id)
        if (data.exportId !== id || data.scope !== scope.scope) throw Error()
        const url = URL.createObjectURL(
          new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' }),
        )
        const link = document.createElement('a')
        link.href = url
        link.download = `eterate-${id}.json`
        link.click()
        setTimeout(() => URL.revokeObjectURL(url), 1000)
      }
    } catch (e) {
      const code = isAxiosError(e) ? e.response?.data?.code : undefined
      if (download && isAxiosError(e) && [409, 410, 404].includes(e.response?.status ?? 0))
        void query.refetch()
      setError(
        code === 'export_withdrawn'
          ? 'Dữ liệu đã thay đổi. Chọn lại phạm vi.'
          : code === 'export_expired'
            ? 'Tệp đã hết hạn.'
            : code === 'export_not_ready'
              ? 'Tệp đang chuẩn bị.'
              : 'Không thể hoàn tất yêu cầu. Vui lòng thử lại.',
      )
    } finally {
      setBusy(false)
    }
  }
  return (
    <section className="panel grid justify-items-start gap-3">
      <h2>Xuất dữ liệu</h2>
      <p>
        Tệp JSON có thể chứa thông tin riêng tư. Tệp chỉ có thể tải trong tối đa 24 giờ sau khi sẵn
        sàng.
      </p>
      {id &&
        (query.isError ? (
          <ErrorState retry={() => void query.refetch()} />
        ) : !file ? (
          <LoadingState />
        ) : file.state === 'pending' ? (
          <p role="status">Đang chuẩn bị tệp…</p>
        ) : file.state === 'ready' && file.expiresAt && Date.parse(file.expiresAt) > Date.now() ? (
          <>
            <p role="status">Có thể tải đến {new Date(file.expiresAt).toLocaleString('vi-VN')}</p>
            <Button disabled={busy} onClick={() => void run(true)}>
              Tải tệp JSON
            </Button>
          </>
        ) : (
          <p role="status">
            {file.reason === 'source_removed'
              ? 'Tệp đã bị thu hồi vì dữ liệu nguồn đã bị xóa.'
              : file.state === 'failed'
                ? 'Không tạo được tệp.'
                : 'Tệp đã hết hạn.'}
          </p>
        ))}
      {(!id || (file && file.state !== 'pending')) && (
        <Button
          disabled={busy}
          variant={id ? 'outline' : 'default'}
          onClick={() => void run(false)}
        >
          {id ? 'Yêu cầu tệp mới' : 'Yêu cầu xuất dữ liệu'}
        </Button>
      )}
      {error && <p role="alert">{error}</p>}
    </section>
  )
}
