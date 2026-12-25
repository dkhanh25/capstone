import { useState } from 'react'
import { useListEvidence } from '@/api/generated/uc02-evidence'
import { Button } from '@/components/ui'
export function SourcePicker({
  goalId,
  value,
  change,
}: {
  goalId: string
  value: string
  change: (id: string) => void
}) {
  const [cursor, setCursor] = useState<string>()
  const list = useListEvidence(goalId, { cursor, limit: 100 })
  return (
    <div className="grid min-w-0 gap-2">
      <label className="grid min-w-0 gap-1">
        Minh chứng đính kèm
        <select className="filter w-full" value={value} onChange={(e) => change(e.target.value)}>
          <option value="">Không đính kèm</option>
          {list.isSuccess &&
            list.data.items.map((r) => (
              <option key={r.id} value={r.revisionId}>
                {r.title} · Bản {r.revisionNo}
              </option>
            ))}
        </select>
      </label>
      {list.isError && (
        <Button type="button" variant="outline" onClick={() => void list.refetch()}>
          Tải lại minh chứng
        </Button>
      )}
      {(cursor || list.data?.nextCursor) && (
        <Button
          type="button"
          variant="outline"
          onClick={() => {
            change('')
            setCursor(list.data?.nextCursor ?? undefined)
          }}
        >
          {list.data?.nextCursor ? 'Minh chứng tiếp theo' : 'Trang đầu'}
        </Button>
      )}
    </div>
  )
}
