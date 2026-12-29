import { isAxiosError } from 'axios'
import { ChevronDown, Clock } from 'lucide-react'
import { Dialog } from 'radix-ui'
import { useState } from 'react'
import { type Action, useUpdateAction } from '@/api/generated/uc05-actions'
import { env } from '@/app/config'
import { Button } from '@/components/ui'
import { ModalBody, ModalContent } from '@/components/ui/modal'
import { DurationDial, validMinutes } from './dial'

type Props = {
  action: Action
  refresh: () => Promise<void>
  disabled?: boolean
  onSaved?: (message: string, action: Action) => void
  variant?: 'outline' | 'hero'
}
export function DurationButton({ action, disabled, variant = 'outline', refresh, onSaved }: Props) {
  const [base, open] = useState<Action>()
  const current = action.step.estimatedMinutes
  const label = current ? `${current} phút` : 'Thời lượng'
  if (
    disabled ||
    env.VITE_ENABLE_ACTION_WRITES !== 'true' ||
    action.state === 'completed' ||
    action.state === 'skipped'
  )
    return current ? (
      <span className="inline-flex items-center gap-2">
        <Clock size={16} aria-hidden />
        {label}
      </span>
    ) : null
  return (
    <Dialog.Root open={!!base} onOpenChange={(next) => open(next ? action : undefined)}>
      <Dialog.Trigger asChild>
        <Button
          variant={variant === 'hero' ? 'ghost' : 'outline'}
          className={
            variant === 'hero'
              ? 'min-h-11 rounded-lg px-2 text-inherit hover:bg-white/10 hover:text-inherit'
              : 'min-h-10 gap-2'
          }
          aria-label={`Chỉnh thời lượng, ${current ? label : 'chưa đặt'}`}
        >
          <Clock />
          {label}
          <ChevronDown className="size-3.5" />
        </Button>
      </Dialog.Trigger>
      {base && (
        <DurationDialog
          base={base}
          action={action}
          refresh={refresh}
          close={(updated) => {
            open(undefined)
            if (updated)
              onSaved?.(`Đã lưu thời lượng ${updated.step.estimatedMinutes} phút.`, updated)
          }}
        />
      )}
    </Dialog.Root>
  )
}
function DurationDialog({
  base,
  action,
  refresh,
  close,
}: {
  base: Action
  action: Action
  refresh: Props['refresh']
  close: (updated?: Action) => void
}) {
  const [minutes, setMinutes] = useState<number | null>(base.step.estimatedMinutes ?? 15)
  const [conflict, setConflict] = useState(false)
  const [error, fail] = useState('')
  const update = useUpdateAction()
  const stale = conflict || action.etag !== base.etag
  const busy = update.isPending || update.isSuccess
  async function save() {
    if (!validMinutes(minutes) || stale || busy || minutes === base.step.estimatedMinutes) return
    fail('')
    try {
      const result = await update.mutateAsync({
        id: base.id,
        headers: { 'If-Match': base.etag },
        data: { estimatedMinutes: minutes },
      })
      await refresh()
      close(result.action)
    } catch (err) {
      const status = isAxiosError(err) ? err.response?.status : undefined
      if (status === 412) setConflict(true)
      if (status === 412 || status === 409 || status === 404 || !status) await refresh()
      fail(
        status === 422
          ? 'Thời lượng không hợp lệ. Chọn lại số phút.'
          : 'Chưa thể lưu thời lượng. Vui lòng thử lại.',
      )
    }
  }
  return (
    <ModalContent
      onEscapeKeyDown={(event) => {
        if (busy) event.preventDefault()
      }}
      onInteractOutside={(event) => {
        if (busy) event.preventDefault()
      }}
      title="Thời gian cho lần này"
      phone="bottom"
      focusField={false}
      className="max-w-[515px] [&_[data-slot=button]]:font-semibold rounded-[14px] border-0 bg-card shadow-[0_32px_90px_#15160e33] [&_h2]:text-[22px] [&_h2]:font-extrabold [&_h2]:tracking-[-0.9px] [&>div:first-child]:items-center [&>div:first-child]:px-4 sm:[&>div:first-child]:px-[25px]"
      onOpenAutoFocus={(event) => {
        const dial = (event.currentTarget as HTMLElement).querySelector<HTMLInputElement>(
          'input[type=range]',
        )
        if (dial) {
          event.preventDefault()
          dial.focus()
        }
      }}
    >
      <ModalBody className="gap-4 px-4 pt-0 sm:px-[25px]">
        <div className="border-t pt-[18px]">
          <fieldset disabled={busy} className="grid min-w-0 gap-4">
            <DurationDial
              minutes={minutes}
              change={(n) => {
                setMinutes(n)
                fail('')
              }}
            />
          </fieldset>
        </div>
        <p className="text-[13px] leading-5 tracking-[-0.2px] text-muted-foreground">
          Thời lượng mới giữ nguyên nội dung của bước hiện tại.
        </p>
        {base.latestResult?.actionRevisionId === base.revisionId && (
          <p className="text-[13px]">Kết quả đã ghi sẽ thuộc về bản cũ của bước.</p>
        )}
        {stale ? (
          <p role="alert">Bước đã thay đổi. Đóng và mở lại để xem thời lượng mới nhất.</p>
        ) : (
          error && <p role="alert">{error}</p>
        )}
        <div className="mt-1.5 flex items-center justify-end gap-3">
          <Button
            variant="outline"
            className="min-h-10 rounded-lg px-4"
            disabled={busy}
            onClick={() => close()}
          >
            Hủy
          </Button>
          <Button
            className="min-h-11 rounded-lg bg-linear-to-b from-[#393a35] to-primary px-4 shadow-sm hover:from-primary hover:to-black"
            disabled={
              busy || stale || !validMinutes(minutes) || minutes === base.step.estimatedMinutes
            }
            onClick={() => void save()}
          >
            {busy ? 'Đang lưu…' : 'Lưu thời lượng'}
          </Button>
        </div>
      </ModalBody>
    </ModalContent>
  )
}
