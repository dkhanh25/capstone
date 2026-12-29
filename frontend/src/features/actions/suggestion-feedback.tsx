import { useState } from 'react'
import type { Feedback, FeedbackInput } from '@/api/generated/uc05-progress'
import { useRecordSuggestionFeedback } from '@/api/generated/uc05-progress'
import { Button } from '@/components/ui'
import { useIntent } from '@/lib/use-intent'

type Props = { id: string; version: string; initial?: Feedback }
export function SuggestionFeedback({ id, version, initial }: Props) {
  const [current, set] = useState(initial)
  const [reason, change] = useState(initial?.reason ?? '')
  const intent = useIntent()
  const write = useRecordSuggestionFeedback()
  const code = write.error?.response?.data?.code
  const stale = code === 'suggestion_changed' || code === 'feedback_changed'
  function rate(rating: FeedbackInput['rating']) {
    if (write.isPending || stale) return
    const base = { expectedFeedbackId: current?.id ?? null, suggestionVersionId: version }
    const data: FeedbackInput =
      rating === 'withdrawn'
        ? { ...base, rating, reason: null }
        : { ...base, rating, reason: reason.trim() || null }
    write.mutate(
      { id, data, headers: { 'Idempotency-Key': intent.key([id, data]) } },
      {
        onSuccess: (result) => {
          intent.clear()
          set(result)
          change(result.reason ?? '')
        },
      },
    )
  }
  return (
    <fieldset disabled={write.isPending || stale} className="grid min-w-0 gap-3">
      <legend className="mb-2 font-semibold">Gợi ý này có hữu ích không?</legend>
      <label>
        Lý do (không bắt buộc)
        <textarea
          className="mt-2 block w-full rounded-[9px] border border-input bg-card p-3"
          value={reason}
          onChange={(e) => change(e.target.value)}
        />
      </label>
      <div className="flex flex-wrap gap-2">
        <Button
          variant="outline"
          aria-pressed={current?.rating === 'useful'}
          onClick={() => rate('useful')}
        >
          Hữu ích
        </Button>
        <Button
          variant="outline"
          aria-pressed={current?.rating === 'not_useful'}
          onClick={() => rate('not_useful')}
        >
          Không hữu ích
        </Button>
        {current && current.rating !== 'withdrawn' && (
          <Button variant="outline" onClick={() => rate('withdrawn')}>
            Rút phản hồi
          </Button>
        )}
      </div>
      {current && (
        <p role="status">
          {current.rating === 'withdrawn'
            ? 'Đã rút phản hồi.'
            : current.rating === 'useful'
              ? 'Đã ghi nhận hữu ích.'
              : 'Đã ghi nhận không hữu ích.'}
        </p>
      )}
      {write.isError && (
        <p role="alert">
          {stale
            ? 'Gợi ý hoặc phản hồi đã đổi. Hãy tải lại dữ liệu trước khi đánh giá.'
            : 'Chưa lưu được phản hồi. Hãy thử lại.'}
        </p>
      )}
    </fieldset>
  )
}
