import { Button, Skeleton } from '@/components/ui'
export function LoadingState() {
  return (
    <div role="status" className="grid gap-2">
      <span className="sr-only">Đang tải…</span>
      <Skeleton className="h-20" />
      <Skeleton className="h-20" />
    </div>
  )
}
export function ErrorState({ retry, expired = false }: { retry: () => void; expired?: boolean }) {
  return (
    <div className="panel space-y-4" role="alert">
      <p>
        {expired
          ? 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.'
          : 'Không tải được dữ liệu. Vui lòng thử lại.'}
      </p>
      <Button onClick={retry}>Thử lại</Button>
    </div>
  )
}
