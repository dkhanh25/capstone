import { useQueryClient } from '@tanstack/react-query'
import { useNavigate } from '@tanstack/react-router'
import { isAxiosError } from 'axios'
import { useEffect, useState } from 'react'
import { sessionKey } from '@/api'
import {
  confirmDeletion,
  type DeletionPreview,
  type DeletionStatus,
  type DeletionTarget,
  getDeletionStatus,
  previewDeletion,
} from '@/api/generated/uc09-deletions'
import { env } from '@/app/config'
import { Button } from '@/components/ui'
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetTitle,
  SheetTrigger,
} from '@/components/ui/sheet'
import { useIntent } from '@/lib/use-intent'
import { useWorkspace } from '@/stores'

const names = {
  account: 'Tài khoản',
  goals: 'Mục tiêu',
  evidence: 'Minh chứng',
  criteria: 'Tiêu chí',
  plans: 'Kế hoạch',
  reminders: 'Lịch nhắc',
  exports: 'Tệp xuất',
  reviews: 'Tổng kết',
  feedback: 'Phản hồi',
  inference: 'Phân tích',
}
let pending: { id: string; receipt: string | null } | undefined

export function DeleteData({ target, label }: { target: DeletionTarget; label: string }) {
  const [open, setOpen] = useState(false)
  const [preview, set] = useState<DeletionPreview>()
  const [checked, check] = useState(false)
  const [busy, wait] = useState(false)
  const [error, show] = useState('')
  const intent = useIntent()
  const client = useQueryClient()
  const navigate = useNavigate()
  if (env.VITE_ENABLE_PRIVACY !== 'true') return null
  function close() {
    if (busy) return
    setOpen(false)
    set(undefined)
    check(false)
    show('')
    intent.clear()
  }
  async function view() {
    if (busy) return
    wait(true)
    show('')
    check(false)
    try {
      const response = await previewDeletion(target, { 'Idempotency-Key': intent.key(target) })
      if (
        response.target.scope !== target.scope ||
        ('targetId' in target &&
          (!('targetId' in response.target) || response.target.targetId !== target.targetId)) ||
        (target.scope === 'account' && !response.statusReceipt)
      )
        throw Error()
      set(response)
      intent.clear()
    } catch {
      show('Không thể xem trước. Vui lòng thử lại.')
    } finally {
      wait(false)
    }
  }
  async function submit() {
    if (!preview || !checked || busy) return
    wait(true)
    show('')
    const body = { previewId: preview.previewId, confirmed: true } as const
    let accepted = false
    try {
      const result = await confirmDeletion(body, { 'Idempotency-Key': intent.key(body) })
      accepted = result.id === preview.requestId
    } catch (e) {
      if (isAxiosError(e) && e.response?.status === 409) {
        set(undefined)
        check(false)
        intent.clear()
        show('Phạm vi đã thay đổi hoặc bản xem trước hết hạn. Hãy xem lại trước khi xác nhận.')
        wait(false)
        return
      }
      if (isAxiosError(e) && e.response && e.response.status < 500) {
        show('Không thể xác nhận yêu cầu. Hãy kiểm tra lại quyền truy cập.')
        wait(false)
        return
      }
    }
    if (!accepted) {
      try {
        await getDeletionStatus(preview.requestId, auth(preview.statusReceipt))
      } catch {
        show('Chưa xác nhận được kết quả. Thử lại cùng yêu cầu này.')
        wait(false)
        return
      }
    }
    pending = { id: preview.requestId, receipt: preview.statusReceipt }
    await client.cancelQueries()
    if (target.scope === 'account') localStorage.removeItem(sessionKey)
    useWorkspace.getState().select()
    await navigate({ to: '/deletion-status', replace: true })
    client.clear()
  }
  return (
    <Sheet open={open} onOpenChange={(v) => (v ? setOpen(true) : close())}>
      <SheetTrigger
        className="min-h-11 font-semibold text-destructive underline"
        onClick={() => void view()}
      >
        Xem trước khi xóa
      </SheetTrigger>
      <SheetContent
        side="bottom"
        showCloseButton={false}
        className="mx-auto max-h-[90dvh] max-w-xl overflow-auto rounded-t-2xl p-6 [overflow-wrap:anywhere]"
      >
        <SheetTitle>Xác nhận phạm vi xóa</SheetTitle>
        <SheetDescription>{label}</SheetDescription>
        {preview && (
          <>
            <p>Những dữ liệu có thể bị ảnh hưởng</p>
            <ul className="list-inside list-disc">
              {preview.affected.map((type) => (
                <li key={type}>{names[type]}</li>
              ))}
            </ul>
            <p>{preview.retentionNotice}</p>
            <p>Xem trước có hiệu lực đến {new Date(preview.expiresAt).toLocaleString('vi-VN')}.</p>
            {target.scope === 'account' && (
              <p>Bạn sẽ bị đăng xuất. Giữ trang trạng thái mở để theo dõi yêu cầu.</p>
            )}
            <label className="flex items-center gap-3">
              <input
                type="checkbox"
                disabled={busy}
                checked={checked}
                onChange={(e) => check(e.target.checked)}
              />
              Tôi hiểu việc xóa không thể hoàn tác.
            </label>
          </>
        )}
        {busy && <p role="status">Đang xử lý…</p>}
        {error && <p role="alert">{error}</p>}
        <div className="flex flex-wrap gap-3">
          <Button disabled={busy} variant="outline" onClick={close}>
            Hủy
          </Button>
          {preview ? (
            <Button
              disabled={busy || !checked}
              className="bg-destructive text-white"
              onClick={() => void submit()}
            >
              Xác nhận xóa
            </Button>
          ) : (
            !busy && <Button onClick={() => void view()}>Xem lại phạm vi</Button>
          )}
        </div>
      </SheetContent>
    </Sheet>
  )
}
function auth(receipt: string | null) {
  return receipt ? { headers: { Authorization: `Bearer ${receipt}` } } : undefined
}

export function DeletionPage() {
  const [job] = useState(() => pending)
  const [result, set] = useState<DeletionStatus>()
  const [error, fail] = useState(false)
  useEffect(() => {
    if (!job || error) return
    const controller = new AbortController()
    let timer: ReturnType<typeof setTimeout>
    async function poll() {
      if (!job) return
      try {
        const data = await getDeletionStatus(job.id, auth(job.receipt), controller.signal)
        if (controller.signal.aborted) return
        set(data)
        if (data.state === 'processing') timer = setTimeout(poll, 2000)
        else pending = undefined
      } catch {
        if (!controller.signal.aborted) fail(true)
      }
    }
    void poll()
    return () => {
      controller.abort()
      clearTimeout(timer)
    }
  }, [job, error])
  return (
    <main className="mx-auto grid max-w-xl gap-5 p-6">
      <h1>Trạng thái xóa</h1>
      {!job ? (
        <p>Không còn biên nhận trong trang này.</p>
      ) : error ? (
        <>
          <p role="alert">Không thể kiểm tra trạng thái xóa.</p>
          <Button
            onClick={() => {
              fail(false)
            }}
          >
            Thử lại
          </Button>
        </>
      ) : (
        <p role="status">
          {result?.state === 'deleted'
            ? 'Đã xóa dữ liệu.'
            : result?.state === 'failed'
              ? 'Chưa xóa xong. Quyền truy cập vẫn bị chặn.'
              : 'Đã ngừng truy cập. Đang xóa dữ liệu…'}
        </p>
      )}
      <a className="underline" href={job?.receipt ? '/' : '/goals'}>
        Quay lại
      </a>
    </main>
  )
}
