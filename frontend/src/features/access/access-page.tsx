import { useForm, useStore } from '@tanstack/react-form'
import { isAxiosError } from 'axios'
import { Eye, EyeOff, MailCheck } from 'lucide-react'
import { useEffect, useState } from 'react'
import { fieldErrors, type Problem, sessionKey } from '@/api'
import {
  confirmEmailVerification,
  confirmRecovery,
  createSession,
  registerAccount,
  requestEmailVerification,
  requestRecovery,
} from '@/api/generated/uc00-accounts'
import { env } from '@/app/config'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { destination } from './destination'
import {
  type Field,
  invalidLink,
  labels,
  readChallenge,
  type Screen,
  screens,
  type Values,
  validate,
} from './model'

type Props = {
  initial: Screen
  next?: string
  expired?: boolean
  message?: string
}
const link = 'min-h-10 font-medium text-ring hover:underline'
export function AccessPage({ initial, next, expired, message }: Props) {
  const emailLink = initial === 'verify' || initial === 'reset'
  const [challenge] = useState(() => (emailLink ? readChallenge() : undefined))
  const [screen, setScreen] = useState<Screen>(initial)
  const [notice, setNotice] = useState(message ?? '')
  const [receipt, setReceipt] = useState(false)
  const [initialEmail, setInitialEmail] = useState('')
  const [error, setError] = useState(
    expired ? 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.' : '',
  )
  const [errors, setErrors] = useState<Partial<Values>>({})
  const [visible, setVisible] = useState(false)
  const [retryAt, setRetryAt] = useState(0)
  const confirming = screen === 'verify' || screen === 'reset'
  const [title, action, fields] = screens[screen]
  const creating = screen === 'register' || screen === 'reset'
  useEffect(() => {
    if (emailLink) history.replaceState(history.state, '', location.pathname)
  }, [emailLink])
  useEffect(() => {
    if (!retryAt) return
    const timer = setTimeout(() => setRetryAt(0), Math.max(0, retryAt - Date.now()))
    return () => clearTimeout(timer)
  }, [retryAt])
  function move(to: Screen, message = '', email = '') {
    if (confirming) {
      history.replaceState(
        { ...history.state, accessScreen: to, accessMessage: message },
        '',
        '/login',
      )
    }
    setError('')
    setNotice(message)
    setErrors({})
    setVisible(false)
    setReceipt(false)
    resetForm(email)
    setScreen(to)
  }
  function showIssues(issues: Partial<Values>) {
    setErrors(issues)
    const first = fields.find((key) => issues[key])
    if (first) document.getElementsByName(first)[0]?.focus()
    return !!first
  }
  const form = useForm({
    defaultValues: { displayName: '', email: initialEmail, password: '', confirmation: '' },
    onSubmit: async ({ value }) => {
      setError('')
      setNotice('')
      if (showIssues(validate(screen, value))) return
      const email = value.email.trim(),
        password = value.password
      try {
        switch (screen) {
          case 'login': {
            const grant = await createSession({ email, password })
            try {
              localStorage.setItem(sessionKey, grant.accessToken)
            } catch {
              setError('Không lưu được phiên. Hãy cho phép trình duyệt lưu dữ liệu rồi thử lại.')
              return
            }
            window.location.replace(destination(next))
            return
          }
          case 'register':
            await registerAccount({ displayName: value.displayName.trim(), email, password })
            break
          case 'resend':
            await requestEmailVerification({ email })
            break
          case 'forgot':
            await requestRecovery({ email })
            break
          case 'verify':
            if (!challenge) return
            await confirmEmailVerification(challenge.id, { token: challenge.token, password })
            move('login', 'Email đã được xác minh. Vui lòng đăng nhập.')
            return
          case 'reset':
            if (!challenge) return
            await confirmRecovery(challenge.id, { token: challenge.token, newPassword: password })
            localStorage.removeItem(sessionKey)
            move('login', 'Đã đặt lại mật khẩu. Vui lòng đăng nhập lại.')
            return
        }
        resetForm(email)
        setReceipt(true)
      } catch (reason) {
        const response = isAxiosError<Problem>(reason) ? reason.response : undefined
        if (response?.status === 401) setError('Email hoặc mật khẩu chưa đúng.')
        else if (response?.status === 429) {
          const wait = response.headers['retry-after']
          setRetryAt(
            Number.isFinite(Number(wait))
              ? Date.now() + Number(wait) * 1000
              : Date.parse(wait) || Date.now() + 60000,
          )
          setError('Bạn đã thử quá nhiều lần. Vui lòng chờ rồi thử lại.')
        } else if (response?.status === 422) {
          if (
            response.data.code === 'invalid_recovery_challenge' ||
            response.data.code === 'invalid_verification_challenge'
          )
            setError(invalidLink)
          else {
            const mapped = fieldErrors(response.data)
            const issues: Partial<Values> = {}
            for (const key of fields)
              if (mapped[key] || (key === 'password' && mapped.newPassword))
                issues[key] = 'Vui lòng kiểm tra lại thông tin này.'
            if (!showIssues(issues)) setError('Vui lòng kiểm tra lại thông tin.')
          }
        } else
          setError(
            screen === 'login'
              ? 'Chưa thể đăng nhập. Vui lòng thử lại.'
              : 'Chưa xác nhận được kết quả. Hãy kiểm tra email hoặc thử đăng nhập.',
          )
      }
    },
  })
  function resetForm(email: string) {
    setInitialEmail(email)
    form.reset({ email, password: '', confirmation: '', displayName: '' })
  }
  const pending = useStore(form.store, (s) => s.isSubmitting)
  const email = useStore(form.store, (s) => s.values.email)
  const go = (to: Screen) => move(to, '', email)
  const missing = confirming && !challenge
  function autocomplete(key: Field) {
    if (key === 'displayName') return 'nickname'
    if (key === 'email') return screen === 'login' ? 'username' : 'email'
    return creating ? 'new-password' : 'current-password'
  }
  return (
    <main className="flex min-h-dvh w-full max-w-md flex-col justify-center px-4 py-8 sm:px-6">
      <strong className="brand mb-3 justify-center">
        <i aria-hidden />
        {env.VITE_APP_NAME}
      </strong>
      <section className="panel grid gap-5 sm:p-8">
        <h1 className="text-2xl">{receipt ? 'Kiểm tra hộp thư' : title}</h1>
        {receipt ? (
          <div className="grid gap-4" role="status">
            <MailCheck className="text-ring" aria-hidden />
            <p>
              Nếu địa chỉ email đủ điều kiện, bạn sẽ nhận được liên kết{' '}
              {screen === 'forgot' ? 'đặt lại mật khẩu' : 'xác minh'}. Liên kết có hiệu lực trong 15
              phút.
            </p>
            <Button
              type="button"
              variant="outline"
              onClick={() => go(screen === 'forgot' ? 'forgot' : 'resend')}
            >
              Yêu cầu gửi lại
            </Button>
          </div>
        ) : (
          <>
            {screen === 'verify' && !missing && (
              <p>Nhập mật khẩu bạn đã dùng khi đăng ký để xác minh email.</p>
            )}
            {notice && <p role="status">{notice}</p>}
            {(error || missing) && (
              <p role="alert" className="rounded-lg bg-destructive/5 p-3 text-destructive">
                {missing ? invalidLink : error}
              </p>
            )}
            {!missing && (
              <form
                className="grid gap-4"
                noValidate
                onSubmit={(e) => {
                  e.preventDefault()
                  if (!pending && !retryAt) void form.handleSubmit()
                }}
              >
                {fields.map((key) => (
                  <form.Field key={key} name={key}>
                    {(field) => {
                      const secret = key === 'password' || key === 'confirmation'
                      return (
                        <div className="grid gap-2">
                          <FormTextField
                            label={
                              screen === 'reset' && secret ? `${labels[key]} mới` : labels[key]
                            }
                            name={key}
                            autoComplete={autocomplete(key)}
                            type={
                              secret && !visible ? 'password' : key === 'email' ? 'email' : 'text'
                            }
                            value={field.state.value}
                            error={errors[key]}
                            onChange={(v) => {
                              field.handleChange(v)
                              setErrors((prev) => ({ ...prev, [key]: undefined }))
                            }}
                          />
                          {key === 'password' && creating && (
                            <p className="text-muted-foreground">
                              Ít nhất 15 ký tự, có thể dùng dấu cách.
                            </p>
                          )}
                        </div>
                      )
                    }}
                  </form.Field>
                ))}
                {fields.some((k) => k === 'password') && (
                  <div className="flex flex-wrap items-center justify-between gap-x-2">
                    <button
                      className="flex min-h-10 items-center gap-1 text-sm"
                      type="button"
                      onClick={() => setVisible(!visible)}
                    >
                      {visible ? <EyeOff size={16} /> : <Eye size={16} />}
                      {visible ? 'Ẩn' : 'Hiện'} mật khẩu
                    </button>
                    {screen === 'login' && (
                      <button
                        type="button"
                        className={link}
                        disabled={pending}
                        onClick={() => go('forgot')}
                      >
                        Quên mật khẩu?
                      </button>
                    )}
                  </div>
                )}
                <Button className="h-11" type="submit" disabled={pending || !!retryAt}>
                  {pending ? 'Đang xử lý…' : action}
                </Button>
              </form>
            )}
          </>
        )}
        <div className="grid justify-items-center border-t pt-2">
          {screen === 'login' ? (
            <>
              <div>
                Chưa có tài khoản?{' '}
                <button
                  type="button"
                  disabled={pending}
                  className={link}
                  onClick={() => go('register')}
                >
                  Đăng ký
                </button>
              </div>
              <button
                type="button"
                disabled={pending}
                className={link}
                onClick={() => go('resend')}
              >
                Gửi lại email xác minh
              </button>
            </>
          ) : (
            <>
              {confirming && (
                <button
                  type="button"
                  disabled={pending}
                  className={link}
                  onClick={() => go(screen === 'reset' ? 'forgot' : 'resend')}
                >
                  Yêu cầu liên kết mới
                </button>
              )}
              <button type="button" disabled={pending} className={link} onClick={() => go('login')}>
                Quay lại đăng nhập
              </button>
            </>
          )}
        </div>
      </section>
      {screen === 'login' && (
        <a
          href="/guide"
          className="mt-4 self-center py-3 font-medium text-muted-foreground underline underline-offset-4"
        >
          Eterate dùng để làm gì?
        </a>
      )}
    </main>
  )
}
