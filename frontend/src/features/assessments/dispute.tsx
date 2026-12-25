import { useForm, useStore } from '@tanstack/react-form'
import type { Assessment } from '@/api/generated/uc03-assessments'
import { type CreateDispute, useRecordAssessmentDispute } from '@/api/generated/uc03-dispute'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { useIntent } from '@/lib/use-intent'

export function Dispute({ item }: { item: Assessment }) {
  const mutation = useRecordAssessmentDispute()
  const intent = useIntent()
  const form = useForm({
    defaultValues: { reason: '', reviewTarget: 'evidence' } as CreateDispute,
    onSubmit: ({ value }) => {
      const data = { ...value, reason: value.reason.trim() }
      if (data.reason)
        mutation.mutate({
          id: item.assessmentId,
          data,
          headers: { 'Idempotency-Key': intent.key(data) },
        })
    },
  })
  const v = useStore(form.store, (s) => s.values)
  const review = mutation.data?.review
  const code = mutation.error?.response?.data.code
  if (review) {
    const link =
      review.target === 'mapping'
        ? `proposal-${review.mappingProposalIds[0]}`
        : `source-${review.evidenceRevisionIds[0]}`
    const available = typeof document !== 'undefined' && !!document.getElementById(link)
    return (
      <div>
        <p role="status">Đã ghi nhận phản hồi cho {item.assessmentId}. Kết quả được giữ nguyên.</p>
        <p>
          Phiên bản {review.goalRevisionId} · {review.evidenceRevisionIds.join(', ')} ·{' '}
          {review.mappingDecisionIds.join(', ')}
        </p>
        {!available && (
          <p>Phiên bản gốc chưa mở trên trang này. Hãy kiểm tra lại lịch sử minh chứng.</p>
        )}
        <a className="underline" href={available ? `#${link}` : '#evidence-workspace'}>
          {available ? 'Xem lại nguồn' : 'Về minh chứng'}
        </a>
      </div>
    )
  }
  return (
    <details>
      <summary className="cursor-pointer font-medium">Phản hồi về kết quả</summary>
      <form
        className="mt-3 grid gap-3"
        onSubmit={(e) => {
          e.preventDefault()
          void form.handleSubmit()
        }}
      >
        <FormTextField
          multiline
          label="Lý do chưa đồng ý"
          value={v.reason}
          onChange={(s) => form.setFieldValue('reason', s)}
        />
        <label>
          Xem lại sau khi gửi{' '}
          <select
            className="filter"
            value={v.reviewTarget}
            onChange={(e) =>
              form.setFieldValue(
                'reviewTarget',
                e.target.value === 'mapping' ? 'mapping' : 'evidence',
              )
            }
          >
            <option value="evidence">Minh chứng</option>
            <option value="mapping">Đối chiếu</option>
          </select>
        </label>
        {mutation.isError && (
          <p role="alert">
            {code === 'mapping_review_unavailable'
              ? 'Không có liên kết khả dụng. Hãy chọn xem lại minh chứng.'
              : code === 'resource_not_found'
                ? 'Đánh giá không còn khả dụng.'
                : 'Chưa thể ghi nhận. Kiểm tra lý do và thử lại.'}
          </p>
        )}
        <Button disabled={!v.reason.trim() || mutation.isPending} type="submit">
          Gửi phản hồi
        </Button>
      </form>
    </details>
  )
}
