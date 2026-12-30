import { useState } from 'react'
import {
  type EvidenceSummary,
  listEvidenceRevisions,
  useListEvidence,
} from '@/api/generated/uc02-evidence'
import { Button } from '@/components/ui'
import { kinds } from '@/features/evidence'
import { type SelectedSource, sourceError } from './selection'

export function SourcePicker({
  goalId,
  sources,
  update,
  close,
  next,
  criteria,
}: {
  goalId: string
  sources: SelectedSource[]
  update?: (sources: SelectedSource[]) => void
  close?: () => void
  next: () => void
  criteria: () => void
}) {
  const [cursor, page] = useState<string>()
  const list = useListEvidence(goalId, { limit: 100, cursor })
  const [multiple, setMultiple] = useState(sources.length > 1)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  async function choose(row: EvidenceSummary, checked: boolean) {
    if (!checked) {
      update?.(sources.filter((s) => s.evidenceId !== row.id))
      return
    }
    setLoading(true)
    setError('')
    try {
      const revisions = await listEvidenceRevisions(row.id)
      const current = revisions.items.find((r) => r.revisionId === row.revisionId)
      if (!current || revisions.currentRevisionId !== row.revisionId) {
        setError('Phiên bản đã thay đổi. Vui lòng chọn lại.')
        void list.refetch()
        return
      }
      update?.([
        ...(multiple ? sources.filter((s) => s.evidenceId !== row.id) : []),
        { ...current, evidenceId: row.id },
      ])
    } catch {
      setError('Không tải được phiên bản. Hãy chọn lại.')
    } finally {
      setLoading(false)
    }
  }
  const invalid = sourceError(sources)
  return (
    <>
      <p className="text-muted-foreground">
        {multiple ? 'Chọn tối đa 5 nguồn' : 'Chọn một nguồn'} cho lượt đối chiếu này. Không gửi dữ
        liệu ra ngoài.
      </p>
      {list.isPending ? (
        <p role="status">Đang tải…</p>
      ) : list.isError ? (
        <Button onClick={() => void list.refetch()}>Tải lại minh chứng</Button>
      ) : (
        <fieldset disabled={loading} className="divide-y">
          {list.data.items.map((row) => (
            <label key={row.id} className="flex min-h-16 cursor-pointer items-center gap-3 px-3">
              <input
                type={multiple ? 'checkbox' : 'radio'}
                name="versions"
                className="size-4 shrink-0 accent-[#db430b]"
                checked={sources.some((s) => s.revisionId === row.revisionId)}
                onChange={(e) => void choose(row, e.target.checked)}
              />
              <span className="grid gap-1">
                <strong>{row.title}</strong>
                <span className="text-xs text-muted-foreground">
                  {kinds[row.sourceKind]} · v{row.revisionNo}
                </span>
              </span>
            </label>
          ))}
        </fieldset>
      )}
      {cursor && (
        <Button variant="outline" onClick={() => page(undefined)}>
          Trang đầu
        </Button>
      )}
      {list.data?.nextCursor && (
        <Button variant="outline" onClick={() => page(list.data.nextCursor ?? undefined)}>
          Tiếp theo
        </Button>
      )}
      {error && <p role="alert">{error}</p>}
      {invalid && <p role="status">{invalid}</p>}
      <div className="flex flex-wrap items-center justify-end gap-2">
        <div className="mr-auto flex flex-wrap gap-3 text-xs text-muted-foreground">
          <button
            type="button"
            disabled={loading}
            onClick={() => {
              if (multiple) update?.(sources.slice(0, 1))
              setMultiple(!multiple)
            }}
          >
            {multiple ? 'Chọn một nguồn' : 'Chọn nhiều nguồn'}
          </button>
          <button type="button" disabled={loading || !!invalid} onClick={criteria}>
            Chọn tiêu chí
          </button>
        </div>
        <Button variant="outline" onClick={close}>
          Hủy
        </Button>
        <Button disabled={loading || !!invalid || !list.isSuccess} onClick={next}>
          Xem phạm vi
        </Button>
      </div>
    </>
  )
}
