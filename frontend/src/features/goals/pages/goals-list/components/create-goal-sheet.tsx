import { useQueryClient } from '@tanstack/react-query'
import { Plus } from 'lucide-react'
import { useRef, useState } from 'react'
import { type CreateGoal, getListGoalsQueryKey, useCreateGoal } from '@/api/generated/uc01-goals'
import { Button } from '@/components/ui'
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from '@/components/ui/sheet'
import { useGoalForm } from './use-goal-form'
export function CreateGoalSheet({ onCreated }: { onCreated: (id: string) => void }) {
  const [open, setOpen] = useState(false)
  const client = useQueryClient()
  const intent = useRef<{ body: string; key: string } | null>(null)
  const create = useCreateGoal()
  const problem = create.error?.response?.data
  const { form, pending, formProps, inputs } = useGoalForm({
    problem,
    clearError: () => {
      if (create.isError) create.reset()
    },
    save: async (values) => {
      const data: CreateGoal = { ...values, criteria: [] }
      const body = JSON.stringify(data)
      if (intent.current?.body !== body) intent.current = { body, key: crypto.randomUUID() }
      const goal = await create
        .mutateAsync({ data, headers: { 'Idempotency-Key': intent.current.key } })
        .catch(() => null)
      if (!goal) return
      await client.invalidateQueries({ queryKey: getListGoalsQueryKey() })
      onCreated(goal.id)
      dismiss()
    },
  })
  function dismiss() {
    intent.current = null
    form.reset()
    create.reset()
    setOpen(false)
  }
  return (
    <Sheet
      open={open}
      onOpenChange={(next) => {
        if (form.state.isSubmitting) return
        if (next) setOpen(true)
        else dismiss()
      }}
    >
      <SheetTrigger asChild>
        <Button>
          <Plus aria-hidden />
          Tạo mục tiêu
        </Button>
      </SheetTrigger>
      <SheetContent
        showCloseButton={false}
        className="w-full overflow-y-auto p-5 sm:max-w-md sm:p-7"
        onInteractOutside={(event) => event.preventDefault()}
      >
        <SheetHeader className="gap-2 p-0">
          <SheetTitle className="text-xl">Tạo mục tiêu</SheetTitle>
          <SheetDescription>
            Bạn muốn làm được gì? Hãy mô tả một kết quả cụ thể, chẳng hạn như viết kiểm thử cho API.
          </SheetDescription>
        </SheetHeader>
        <form {...formProps} className="grid gap-5 pt-2">
          {inputs}
          <p className="rounded-lg bg-muted p-4 text-sm">
            Mục tiêu này chưa có tiêu chí đánh giá. Bạn vẫn có thể làm việc thủ công.
          </p>
          {create.isError && (
            <p role="alert" className="text-destructive">
              {problem?.status === 422
                ? 'Kiểm tra lại thông tin mục tiêu.'
                : problem?.status === 409
                  ? 'Yêu cầu bị trùng. Hãy kiểm tra danh sách trước khi thay đổi nội dung.'
                  : problem?.status === 401
                    ? 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.'
                    : 'Chưa xác nhận được kết quả. Thử lại với nội dung hiện tại để tránh tạo trùng.'}
            </p>
          )}
          <div className="flex flex-wrap justify-end gap-2 border-t pt-4">
            <Button type="button" variant="outline" disabled={pending} onClick={dismiss}>
              Hủy
            </Button>
            <Button
              type="submit"
              disabled={pending || problem?.status === 409 || problem?.status === 401}
            >
              {pending ? 'Đang lưu…' : 'Lưu mục tiêu'}
            </Button>
          </div>
        </form>
      </SheetContent>
    </Sheet>
  )
}
