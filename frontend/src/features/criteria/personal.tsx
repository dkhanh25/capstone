import { useQueryClient } from '@tanstack/react-query'
import { useState } from 'react'
import { type Goal, getListGoalsQueryKey } from '@/api/generated/uc01-goals'
import {
  getListPersonalCriteriaQueryKey,
  type PersonalCriterionVersion,
  useArchivePersonalCriterion,
  useListPersonalCriteria,
  useListPersonalCriterionVersions,
} from '@/api/generated/uc11-personal-criteria'
import { ConfirmDialog, Facts, Status } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button } from '@/components/ui'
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
  const [base, setBase] = useState<PersonalCriterionVersion>()
  const [cursor, setCursor] = useState<string>()
  const [saved, setSaved] = useState('')
  const list = useListPersonalCriteria({ cursor, limit: 20 }, { query: { staleTime: 0 } })
  const items = list.data?.items ?? []
  const selected = id ?? items[0]?.id
  function edit(version?: PersonalCriterionVersion) {
    setBase(version)
    setSaved('')
    setEditing(true)
  }
  if (editing)
    return (
      <PersonalEditor
        key={base?.versionId ?? 'create'}
        initial={base}
        close={(value) => {
          setEditing(false)
          if (value) {
            open(value.id)
            setSaved(`Đã lưu bản ${value.versionNo} của “${value.title}”.`)
          }
        }}
      />
    )
  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <p className="max-w-xl text-muted-foreground">
          Tiêu chí bạn tự đặt, chỉ bạn xem được. Không tương đương với bộ tiêu chí chung.
        </p>
        <Button onClick={() => edit()}>Tạo tiêu chí cá nhân</Button>
      </div>
      {saved && <p role="status">{saved}</p>}
      {list.isError ? (
        <ErrorState retry={() => void list.refetch()} />
      ) : list.isPending ? (
        <LoadingState />
      ) : !selected ? (
        <p className="panel">Bạn chưa có tiêu chí cá nhân nào.</p>
      ) : (
        <div className="goals">
          <div className="panel list goal-choices">
            {items.map((item) => (
              <button
                type="button"
                className="rounded-lg"
                key={item.id}
                aria-pressed={item.id === selected}
                onClick={() => {
                  setSaved('')
                  open(item.id)
                }}
              >
                <span className="min-w-0 flex-1">
                  <strong>{item.latestVersion.title}</strong>
                  <span className="description">
                    {item.latestVersion.conditions.length} điều kiện, bản{' '}
                    {item.latestVersion.versionNo}
                  </span>
                </span>
                {item.state === 'archived' && <Status>Đã lưu trữ</Status>}
              </button>
            ))}
            {(cursor || list.data.nextCursor) && (
              <div className="flex gap-2 p-2">
                {cursor && (
                  <Button variant="outline" onClick={() => setCursor(undefined)}>
                    Trang đầu
                  </Button>
                )}
                {list.data.nextCursor && (
                  <Button
                    variant="outline"
                    onClick={() => setCursor(list.data.nextCursor ?? undefined)}
                  >
                    Tiếp theo
                  </Button>
                )}
              </div>
            )}
          </div>
          <Versions
            key={selected}
            id={selected}
            goal={goal}
            archived={items.find((item) => item.id === selected)?.state === 'archived'}
            edit={edit}
          />
        </div>
      )}
    </>
  )
}

function Versions({
  id,
  goal,
  archived,
  edit,
}: {
  id: string
  goal?: Goal
  archived: boolean
  edit: (version: PersonalCriterionVersion) => void
}) {
  const [cursor, setCursor] = useState<string>()
  const client = useQueryClient()
  const archive = useArchivePersonalCriterion()
  const query = useListPersonalCriterionVersions(
    id,
    { cursor, limit: 10 },
    { query: { staleTime: 0 } },
  )
  if (query.isError)
    return query.error.response?.status === 404 ? (
      <p className="panel" role="alert">
        Tiêu chí không khả dụng.
      </p>
    ) : (
      <ErrorState retry={() => void query.refetch()} />
    )
  if (query.isPending) return <LoadingState />
  return (
    <div className="grid min-w-0 gap-4">
      {query.data.items.map((v, i) => {
        const latest = !cursor && i === 0
        return (
          <article className="panel grid min-w-0 gap-4" key={v.versionId}>
            <div>
              <h2>{v.title}</h2>
              <p className="description">
                Bản {v.versionNo}
                {latest ? ' (mới nhất)' : ''}, lưu ngày {formatDate(v.createdAt)}
              </p>
            </div>
            <Facts
              items={[
                ...v.conditions.map((c): [string, string] => [`Điều kiện ${c.ref}`, c.text]),
                ['Nguồn bạn khai báo', v.sources.join('; ')],
              ]}
            />
            {archived ? (
              latest && <p>Tiêu chí đã lưu trữ, không chọn mới hoặc sửa được nữa.</p>
            ) : (
              <Attach
                goal={goal}
                scope="personal"
                id={v.id}
                version={v.versionId}
                label={String(v.versionNo)}
              />
            )}
            {latest && (
              <div className="flex flex-wrap items-center gap-2 border-t pt-4">
                {!archived && (
                  <>
                    <Button variant="outline" onClick={() => edit(v)}>
                      Tạo phiên bản mới
                    </Button>
                    <ConfirmDialog
                      title="Lưu trữ tiêu chí này?"
                      description="Bạn sẽ không chọn mới hoặc sửa được nữa, và không hoàn tác được. Mục tiêu đang dùng vẫn giữ nguyên."
                      action="Lưu trữ"
                      trigger={
                        <Button variant="outline" disabled={archive.isPending}>
                          Lưu trữ
                        </Button>
                      }
                      confirm={() =>
                        archive.mutate(
                          { id },
                          {
                            onSuccess: () => {
                              void client.invalidateQueries({
                                queryKey: getListPersonalCriteriaQueryKey(),
                              })
                              void client.invalidateQueries({ queryKey: getListGoalsQueryKey() })
                            },
                          },
                        )
                      }
                    />
                  </>
                )}
                <DeleteData
                  target={{ scope: 'personal_criterion', targetId: v.id }}
                  label={`“${v.title}” và tất cả phiên bản`}
                />
              </div>
            )}
            {latest && archive.isError && <p role="alert">Chưa lưu trữ được. Hãy thử lại.</p>}
          </article>
        )
      })}
      <div className="flex flex-wrap gap-2">
        {cursor && <Button onClick={() => setCursor(undefined)}>Bản mới nhất</Button>}
        {query.data.nextCursor && (
          <Button variant="outline" onClick={() => setCursor(query.data.nextCursor ?? undefined)}>
            Xem bản cũ hơn
          </Button>
        )}
      </div>
    </div>
  )
}
