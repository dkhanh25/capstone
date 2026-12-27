import { useState } from 'react'
import type { Goal } from '@/api/generated/uc01-goals'
import {
  type PersonalCriterionVersion,
  useListPersonalCriterionVersions,
} from '@/api/generated/uc11-personal-criteria'
import { Button, Input } from '@/components/ui'
import { DeleteData } from '@/features/privacy'
import { formatDate } from '@/lib/date'
import { Attach } from './attach'
import { PersonalEditor } from './personal-editor'

type Props = {
  goal?: Goal
  id?: string
  open: (id: string) => void
  editing: boolean
  setEditing: (v: boolean) => void
}
export function Personal({ goal, id, open, editing, setEditing }: Props) {
  const [input, setInput] = useState(id ?? '')
  const [base, setBase] = useState<PersonalCriterionVersion>()
  const [cursor, setCursor] = useState<string>()
  const [saved, setSaved] = useState('')
  const query = useListPersonalCriterionVersions(
    id ?? '',
    { cursor, limit: 10 },
    { query: { enabled: !!id, staleTime: 0 } },
  )
  const known = goal?.criteria.filter((c) => c.scope === 'personal' && c.title) ?? []
  function lookup(next: string) {
    setCursor(undefined)
    setSaved('')
    setInput(next)
    open(next)
  }
  function edit(version?: PersonalCriterionVersion) {
    setBase(version)
    setSaved('')
    setEditing(true)
  }
  const valid = /^[A-Za-z0-9_-]+$/.test(input.trim())
  if (editing)
    return (
      <PersonalEditor
        key={base?.versionId ?? 'create'}
        initial={base}
        close={(value) => {
          setEditing(false)
          if (value) {
            lookup(value.id)
            setSaved(`Đã lưu bản ${value.versionNo} · ID ${value.id}`)
          }
        }}
      />
    )
  return (
    <>
      <div className="panel grid min-w-0 gap-3">
        <h2>Tiêu chí cá nhân</h2>
        <p>Nhập ID để mở các phiên bản riêng của bạn. Hãy lưu ID sau khi tạo để tra cứu lại.</p>
        <form
          className="flex min-w-0 flex-wrap items-center gap-2"
          onSubmit={(e) => {
            e.preventDefault()
            if (valid) {
              if (id === input.trim()) void query.refetch()
              lookup(input.trim())
            }
          }}
        >
          <Input
            aria-label="ID tiêu chí cá nhân"
            className="min-w-0 flex-auto md:w-48"
            value={input}
            onChange={(e) => setInput(e.target.value)}
          />
          <Button variant="outline" disabled={!valid} type="submit">
            Tra cứu
          </Button>
          <Button type="button" onClick={() => edit()}>
            Tạo tiêu chí cá nhân
          </Button>
        </form>
        {input && !valid && (
          <p role="alert">ID chỉ gồm chữ không dấu, chữ số, dấu gạch ngang hoặc gạch dưới.</p>
        )}
        {!!known.length && (
          <div className="grid min-w-0 gap-1">
            <strong>Đã gắn vào mục tiêu</strong>
            {known.map((p) => (
              <button
                type="button"
                key={p.criterionId}
                className="text-left underline"
                onClick={() => lookup(p.criterionId)}
              >
                {p.title} · {p.criterionId}
              </button>
            ))}
          </div>
        )}
      </div>
      {saved && <p role="status">{saved}</p>}
      {id &&
        (query.isError ? (
          <div className="panel">
            <p role="alert">
              {query.error.response?.status === 404
                ? 'Tiêu chí không khả dụng.'
                : 'Không tải được phiên bản.'}
            </p>
            <Button variant="outline" onClick={() => void query.refetch()}>
              Thử lại
            </Button>
          </div>
        ) : query.isPending ? (
          <p role="status">Đang tải…</p>
        ) : (
          <>
            {!query.data.items.length && <p>Không có phiên bản.</p>}
            {query.data.items.map((v, i) => (
              <article className="panel grid min-w-0 gap-3" key={v.versionId}>
                <span className="description">
                  Cá nhân · {v.id} · Bản {v.versionNo} · {formatDate(v.createdAt)}
                </span>
                <h2>{v.title}</h2>
                {!cursor && i === 0 && (
                  <DeleteData
                    target={{ scope: 'personal_criterion', targetId: v.id }}
                    label={`Tiêu chí và tất cả phiên bản · ${v.title}`}
                  />
                )}
                {v.conditions.map((c) => (
                  <p key={c.ref} className="whitespace-pre-wrap">
                    <strong>{c.ref}</strong> · {c.text}
                  </p>
                ))}
                <p>
                  {v.sources.length
                    ? `Nguồn bạn khai báo · ${v.sources.join(' · ')}`
                    : 'Do bạn định nghĩa.'}{' '}
                  Chưa xác lập mức tương đương với bộ tiêu chí chung.
                </p>
                {!cursor && i === 0 && (
                  <Button className="justify-self-start" variant="outline" onClick={() => edit(v)}>
                    Tạo phiên bản mới
                  </Button>
                )}
                <Attach
                  goal={goal}
                  scope="personal"
                  id={v.id}
                  version={v.versionId}
                  label={String(v.versionNo)}
                />
              </article>
            ))}
            <div className="flex flex-wrap gap-2">
              {cursor && <Button onClick={() => setCursor(undefined)}>Bản mới nhất</Button>}
              {query.data.nextCursor && (
                <Button onClick={() => setCursor(query.data.nextCursor ?? undefined)}>
                  Xem bản cũ hơn
                </Button>
              )}
            </div>
          </>
        ))}
    </>
  )
}
