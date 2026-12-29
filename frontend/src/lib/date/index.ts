import { TZDate } from '@date-fns/tz'
import { format, formatDistanceToNow } from 'date-fns'
import { vi } from 'date-fns/locale'
export const formatDate = (iso: string, zone = 'Asia/Ho_Chi_Minh') =>
  format(new TZDate(iso, zone), 'dd/MM/yyyy', { locale: vi })
export const formatDateTime = (iso: string, zone = 'Asia/Ho_Chi_Minh') =>
  format(new TZDate(iso, zone), 'HH:mm dd/MM/yyyy', { locale: vi })
export const formatRelativeTime = (iso: string) =>
  formatDistanceToNow(new Date(iso), { locale: vi, addSuffix: true })
