import { z } from 'zod'
export const screens = {
  login: ['Đăng nhập', 'Đăng nhập', ['email', 'password']],
  register: ['Tạo tài khoản', 'Đăng ký', ['displayName', 'email', 'password', 'confirmation']],
  forgot: ['Quên mật khẩu', 'Gửi liên kết', ['email']],
  resend: ['Gửi lại email xác minh', 'Gửi lại email', ['email']],
  verify: ['Xác minh email', 'Xác minh email', ['password']],
  reset: ['Đặt lại mật khẩu', 'Lưu mật khẩu mới', ['password', 'confirmation']],
} as const
export type Screen = keyof typeof screens
export const labels = {
  displayName: 'Tên hiển thị',
  email: 'Email',
  password: 'Mật khẩu',
  confirmation: 'Nhập lại mật khẩu',
}
export type Field = keyof typeof labels
export type Values = Record<Field, string>
export const invalidLink = 'Liên kết không hợp lệ hoặc đã hết hạn. Vui lòng yêu cầu liên kết mới.'
export function validate(screen: Screen, values: Values) {
  const errors: Partial<Values> = {}
  for (const key of screens[screen][2]) {
    switch (key) {
      case 'displayName':
        if (!values.displayName.trim()) errors.displayName = 'Nhập tên hiển thị.'
        break
      case 'email':
        if (!z.email().safeParse(values.email.trim()).success)
          errors.email = 'Nhập địa chỉ email hợp lệ.'
        break
      case 'password':
        if (!values.password) errors.password = 'Nhập mật khẩu.'
        else if (
          (screen === 'register' || screen === 'reset') &&
          Array.from(values.password).length < 15
        )
          errors.password = 'Mật khẩu cần ít nhất 15 ký tự.'
        break
      case 'confirmation':
        if (values.confirmation !== values.password)
          errors.confirmation = 'Mật khẩu nhập lại chưa khớp.'
    }
  }
  return errors
}
export function readChallenge() {
  if (typeof window === 'undefined') return
  const params = new URLSearchParams(location.hash.slice(1))
  const id = params.get('id'),
    token = params.get('token')
  if (id && /^[\w-]+$/.test(id) && token) return { id, token }
}
