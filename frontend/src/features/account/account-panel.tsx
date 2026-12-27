import { useForm, useStore } from '@tanstack/react-form'
import { useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { ChevronDown, LogOut, X } from 'lucide-react'
import { useState } from 'react'
import { z } from 'zod'
import { clearSession, sessionKey } from '@/api'
import {
  getGetCurrentSessionQueryKey,
  type Session,
  useEndCurrentSession,
  useUpdateCurrentAccount,
} from '@/api/generated/uc00-accounts'
import { env } from '@/app/config'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import {
  Sheet,
  SheetClose,
  SheetContent,
  SheetDescription,
  SheetTitle,
  SheetTrigger,
} from '@/components/ui/sheet'
import { useWorkspace } from '@/stores'

const nameSchema = z.string().trim().min(1)
function Avatar({ name }: { name: string }) {
  return (
    <span
      aria-hidden
      className="avatar shrink-0 before:content-[attr(data-initial)]"
      data-initial={Array.from(name.trim())[0]}
    />
  )
}

export function AccountPanel({ session }: { session: Session }) {
  const goalId = useWorkspace((s) => s.goalId)
  const [open, setOpen] = useState(false)
  const update = useUpdateCurrentAccount()
  const logout = useEndCurrentSession()
  const busy = update.isPending || logout.isPending
  function changeOpen(next: boolean) {
    if (busy) return
    update.reset()
    logout.reset()
    setOpen(next)
  }
  function signOut() {
    const token = localStorage.getItem(sessionKey)
    logout.mutate(undefined, {
      onSuccess: () => {
        if (localStorage.getItem(sessionKey) === token) clearSession()
      },
    })
  }
  return (
    <Sheet open={open} onOpenChange={changeOpen}>
      <SheetTrigger
        className="flex min-h-11 min-w-11 max-w-[55%] items-center gap-2 rounded-full px-2 hover:bg-muted data-[state=open]:bg-muted"
        aria-label={`Tài khoản, ${session.displayName}`}
      >
        <Avatar name={session.displayName} />
        <span className="hidden truncate sm:inline">{session.displayName}</span>
        <ChevronDown size={16} aria-hidden className="shrink-0" />
      </SheetTrigger>
      <SheetContent
        side="bottom"
        showCloseButton={false}
        className="max-h-[90dvh] gap-6 overflow-y-auto rounded-t-2xl bg-card px-5 pt-4 pb-[max(1.25rem,env(safe-area-inset-bottom))] md:inset-y-0 md:left-auto md:w-96 md:max-h-dvh md:rounded-none md:border-l md:p-6"
      >
        <div className="flex items-center justify-between">
          <SheetTitle className="text-xl">Tài khoản</SheetTitle>
          <SheetClose
            disabled={busy}
            aria-label="Đóng tài khoản"
            className="grid size-11 place-items-center rounded-full hover:bg-muted"
          >
            <X size={20} aria-hidden />
          </SheetClose>
        </div>
        <div className="flex items-center gap-3 border-b pb-5">
          <Avatar name={session.displayName} />
          <div className="min-w-0">
            <strong className="block text-base [overflow-wrap:anywhere]">
              {session.displayName}
            </strong>
            <SheetDescription>
              {session.roles
                .map((role) => (role === 'operator' ? 'Người vận hành' : 'Người học'))
                .join(' · ')}
            </SheetDescription>
          </div>
        </div>
        <ProfileForm session={session} update={update} busy={busy} />
        {env.VITE_ENABLE_PRIVACY === 'true' && (
          <a
            className="flex min-h-11 items-center underline"
            href={goalId ? `/privacy?goalId=${goalId}` : '/privacy'}
          >
            Dữ liệu cá nhân
          </a>
        )}
        {env.VITE_ENABLE_OPERATOR === 'true' && session.roles.includes('operator') && (
          <a className="flex min-h-11 items-center underline" href="/catalog">
            Quản trị bộ tiêu chí
          </a>
        )}
        <div className="grid gap-3 border-t pt-4">
          {logout.isError && (
            <p role="alert" className="text-destructive">
              Chưa thể đăng xuất. Vui lòng thử lại.
            </p>
          )}
          <Button
            variant="outline"
            type="button"
            className="h-11"
            onClick={signOut}
            disabled={busy}
          >
            <LogOut aria-hidden />
            {logout.isPending ? 'Đang đăng xuất…' : 'Đăng xuất'}
          </Button>
        </div>
      </SheetContent>
    </Sheet>
  )
}

function ProfileForm({
  session,
  update,
  busy,
}: {
  session: Session
  update: ReturnType<typeof useUpdateCurrentAccount>
  busy: boolean
}) {
  const client = useQueryClient()
  const [error, setError] = useState('')
  const form = useForm({
    defaultValues: { displayName: session.displayName },
    onSubmit: async ({ value }) => {
      const name = nameSchema.safeParse(value.displayName)
      if (!name.success) {
        setError('Nhập tên hiển thị.')
        document.getElementsByName('displayName')[0]?.focus()
        return
      }
      if (name.data === session.displayName || busy) return
      const token = localStorage.getItem(sessionKey)
      const saved = await update.mutateAsync({ data: { displayName: name.data } }).catch(() => null)
      if (
        !saved ||
        saved.accountId !== session.accountId ||
        localStorage.getItem(sessionKey) !== token
      )
        return
      const queryKey = getGetCurrentSessionQueryKey()
      await client.cancelQueries({ queryKey })
      client.setQueryData(queryKey, saved)
      form.reset({ displayName: saved.displayName })
    },
  })
  const name = useStore(form.store, (s) => s.values.displayName)
  const invalid = isAxiosError(update.error) && update.error.response?.status === 422
  return (
    <form
      noValidate
      onSubmit={(e) => {
        e.preventDefault()
        if (!busy) void form.handleSubmit()
      }}
    >
      <fieldset disabled={busy} className="grid min-w-0 gap-4">
        <form.Field name="displayName">
          {(field) => (
            <FormTextField
              name="displayName"
              autoComplete="nickname"
              label="Tên hiển thị"
              error={invalid ? 'Vui lòng kiểm tra lại tên hiển thị.' : error}
              value={field.state.value}
              onChange={(v) => {
                setError('')
                update.reset()
                field.handleChange(v)
              }}
            />
          )}
        </form.Field>
        {update.isError && !invalid && (
          <p className="text-destructive" role="alert">
            Chưa lưu được tên hiển thị. Vui lòng thử lại.
          </p>
        )}
        {update.isSuccess && <p role="status">Đã lưu hồ sơ.</p>}
        <Button
          type="submit"
          className="h-11"
          disabled={busy || name.trim() === session.displayName}
        >
          {update.isPending ? 'Đang lưu…' : 'Lưu thay đổi'}
        </Button>
      </fieldset>
    </form>
  )
}
