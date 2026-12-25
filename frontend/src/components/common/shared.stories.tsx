import { DataTable } from '@/components/data-table'
import { Button } from '@/components/ui'
import { ConfirmDialog, EmptyState } from './index'
export default { title: 'Common/Patterns' }
export function Empty() {
  return <EmptyState>Chưa có mục tiêu phù hợp.</EmptyState>
}
export function Confirmation() {
  return (
    <ConfirmDialog
      title="Tạm dừng mục tiêu?"
      description="Bạn có thể tiếp tục sau."
      trigger={<Button>Tạm dừng</Button>}
      confirm={() => {}}
    />
  )
}
export function TabularData() {
  return (
    <DataTable
      data={[{ name: 'Đánh giá mã nguồn' }]}
      columns={[{ accessorKey: 'name', header: 'Tên mục tiêu' }]}
    />
  )
}
