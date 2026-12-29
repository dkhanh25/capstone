import { useQueryClient } from '@tanstack/react-query'
import { Plus } from 'lucide-react'
import { useRef, useState } from 'react'
import {
  type CreateGoal,
  type GoalCriterion,
  type GoalSummary,
  getGetGoalQueryKey,
  getListGoalsQueryKey,
  useCreateGoal,
} from '@/api/generated/uc01-goals'
import { getListPublishedCriteriaQueryKey } from '@/api/generated/uc07-catalog'
import { Button } from '@/components/ui'
import { ModalBody, ModalContent, ModalFooter } from '@/components/ui/modal'
import { Sheet, SheetTrigger } from '@/components/ui/sheet'
import { selections } from './criteria'
import { CriteriaPicker } from './criteria-picker'

import { useGoalForm } from './use-goal-form'
export function CreateGoalSheet({
  onCreated,
  items,
}: {
  onCreated: (id: string) => void
  items: GoalSummary[]
}) {
  const [open, setOpen] = useState(false)
  const [pins, setPins] = useState<GoalCriterion[]>([])
  const client = useQueryClient()
  // UC11 lists versions by ID only. Suggest pins already read for this page.
  const known = new Map<string, GoalCriterion>()
  if (open)
    for (const item of items) {
      const detail = client.getQueryData(getGetGoalQueryKey(item.id))
      for (const pin of detail?.criteria ?? [])
        if (pin.scope === 'personal' && pin.selectable && pin.title) known.set(pin.criterionId, pin)
    }
  const intent = useRef<{ body: string; key: string } | null>(null)
  const create = useCreateGoal()
  const problem = create.error?.response?.data
  const { form, pending, formProps, inputs, advanced, show } = useGoalForm({
    problem,
    clearError: () => {
      if (create.isError) create.reset()
    },
    save: async (values) => {
      const data: CreateGoal = { ...values, criteria: selections(pins) }
      const body = JSON.stringify(data)
      if (intent.current?.body !== body) intent.current = { body, key: crypto.randomUUID() }
      const goal = await create
        .mutateAsync({ data, headers: { 'Idempotency-Key': intent.current.key } })
        .catch((error) => {
          if (error.response?.data?.code === 'criterion_retired')
            void client.invalidateQueries({ queryKey: getListPublishedCriteriaQueryKey() })
          return null
        })
      if (!goal) return
      await client.invalidateQueries({ queryKey: getListGoalsQueryKey() })
      onCreated(goal.id)
      dismiss()
    },
  })
  function dismiss() {
    show(false)
    setPins([])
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
          Thêm mục tiêu
        </Button>
      </SheetTrigger>
      <ModalContent
        title="Tạo mục tiêu"
        description="Mô tả một kết quả cụ thể, chẳng hạn “Viết kiểm thử cho API đăng ký”."
        onInteractOutside={(event) => event.preventDefault()}
        onEscapeKeyDown={(event) => {
          if (form.state.isDirty || pins.length) event.preventDefault()
        }}
      >
        <form {...formProps} className="flex min-h-0 flex-1 flex-col">
          <ModalBody>
            {inputs}
            {!advanced && (
              <p className="rounded-lg border bg-muted p-4 text-[13px] leading-relaxed text-muted-foreground">
                Mục tiêu mới có kế hoạch và minh chứng riêng. Bạn có thể tự thêm bước.
              </p>
            )}
            {advanced && (
              <CriteriaPicker
                known={[...known.values()]}
                pins={pins}
                disabled={pending}
                change={(next) => {
                  setPins(next)
                  create.reset()
                }}
              />
            )}
            {create.isError && (
              <p role="alert" className="text-destructive">
                {problem?.status === 422
                  ? 'Kiểm tra lại thông tin mục tiêu.'
                  : problem?.code === 'criterion_retired'
                    ? 'Phiên bản đã ngừng cho chọn mới. Hãy đổi phiên bản hoặc bỏ tiêu chí.'
                    : problem?.status === 409
                      ? 'Yêu cầu bị trùng. Hãy kiểm tra danh sách trước khi thay đổi nội dung.'
                      : problem?.status === 401
                        ? 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.'
                        : 'Chưa xác nhận được kết quả. Thử lại với nội dung hiện tại để tránh tạo trùng.'}
              </p>
            )}
          </ModalBody>
          <ModalFooter>
            <Button type="button" variant="outline" disabled={pending} onClick={dismiss}>
              Hủy
            </Button>
            {advanced ? (
              <Button
                type="submit"
                disabled={pending || problem?.status === 409 || problem?.status === 401}
              >
                {pending ? 'Đang lưu…' : 'Lưu mục tiêu'}
              </Button>
            ) : (
              <Button
                key="choose-criteria"
                type="button"
                onClick={(event) => {
                  event.preventDefault()
                  show(true)
                }}
              >
                Chọn tiêu chí
              </Button>
            )}
          </ModalFooter>
        </form>
      </ModalContent>
    </Sheet>
  )
}
