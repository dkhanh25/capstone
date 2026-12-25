import { Check, Plus, X } from 'lucide-react'
import { useId, useState } from 'react'
import type { GoalCriterion } from '@/api/generated/uc01-goals'
import { type PublishedCriterion, useListPublishedCriteria } from '@/api/generated/uc07-catalog'
import {
  type PersonalCriterionVersion,
  useListPersonalCriterionVersions,
} from '@/api/generated/uc11-personal-criteria'
import { Button, Input } from '@/components/ui'
import { sameCriterion } from './criteria'

type Props = { pins: GoalCriterion[]; change: (pins: GoalCriterion[]) => void }
type Version = PublishedCriterion | PersonalCriterionVersion

function option(v: Version): GoalCriterion {
  return 'content' in v
    ? {
        scope: 'shared',
        criterionId: v.criterionId,
        criterionVersionId: v.criterionVersionId,
        versionLabel: v.versionLabel,
        title: v.content.title,
        role: 'target',
        selectable: true,
      }
    : {
        scope: 'personal',
        criterionId: v.id,
        criterionVersionId: v.versionId,
        versionLabel: String(v.versionNo),
        title: v.title,
        role: 'target',
        selectable: true,
      }
}

function Description({ version }: { version: Version }) {
  const content = 'content' in version ? version.content : null
  return (
    <details className="text-sm">
      <summary className="cursor-pointer font-medium underline underline-offset-4">
        Điều kiện và nguồn
      </summary>
      <div className="grid gap-2 pt-2">
        {content && <p>{content.goalContext}</p>}
        <ul className="grid gap-1">
          {('content' in version ? version.content.conditions : version.conditions).map((c) => (
            <li key={c.ref}>
              <strong>{c.ref}</strong> · {c.text}
            </li>
          ))}
        </ul>
        {content ? (
          <>
            <p>
              <strong>Minh chứng</strong> · {content.acceptedEvidence}
            </p>
            <p>{content.inferenceLimits}</p>
            <p>
              Độ sâu nhiệm vụ {content.taskDepth} do dự án đặt, không phải mức năng lực.{' '}
              {content.adaptationRationale}
            </p>
            {content.sources.map((source) => (
              <p key={source.title + source.locator}>
                {source.claim === 'source_backed' ? 'Theo nguồn' : 'Dự án điều chỉnh'} ·{' '}
                {source.url?.startsWith('https://') ? (
                  <a className="underline" href={source.url} target="_blank" rel="noreferrer">
                    {source.title}
                  </a>
                ) : (
                  source.title
                )}{' '}
                · {source.locator}
              </p>
            ))}
          </>
        ) : (
          'sources' in version && (
            <p>
              {version.sources.length
                ? version.sources.join(' · ')
                : 'Do bạn định nghĩa. Chưa xác lập mức tương đương với bộ tiêu chí chung.'}
            </p>
          )
        )}
      </div>
    </details>
  )
}

function Versions({ pins, change, personalId }: Props & { personalId?: string }) {
  const [cursor, setCursor] = useState<string>()
  const shared = useListPublishedCriteria({ cursor }, { query: { enabled: !personalId } })
  const personal = useListPersonalCriterionVersions(
    personalId ?? '',
    { cursor },
    { query: { enabled: Boolean(personalId) } },
  )
  const query = personalId ? personal : shared
  if (query.isPending) return <p role="status">Đang tải tiêu chí…</p>
  if (query.isError)
    return (
      <div role="alert">
        {query.error.response?.status === 404
          ? 'Không tìm thấy tiêu chí cá nhân.'
          : 'Không tải được tiêu chí.'}
        <Button type="button" variant="link" onClick={() => void query.refetch()}>
          Thử lại
        </Button>
      </div>
    )
  const { items, nextCursor } = query.data
  return (
    <>
      {!items.length && <p>Chưa có tiêu chí để chọn.</p>}
      {items.map((v) => {
        const pin = option(v)
        const previous = pins.find((c) => sameCriterion(c, pin))
        const selected = previous?.criterionVersionId === pin.criterionVersionId
        const action = selected ? 'Đã chọn' : previous ? 'Đổi phiên bản' : 'Chọn tiêu chí'
        function choose() {
          change(
            previous
              ? pins.map((c) => (c === previous ? { ...pin, role: c.role } : c))
              : [...pins, pin],
          )
        }
        return (
          <div className="grid gap-2 border-t py-3" key={pin.criterionVersionId}>
            <div className="text-xs text-muted-foreground">
              {'code' in v ? `${v.code} · ${v.content.domain}` : 'Cá nhân'} · Phiên bản{' '}
              {pin.versionLabel}
            </div>
            <strong>{pin.title}</strong>
            <Description version={v} />
            <Button
              type="button"
              size="sm"
              variant="outline"
              disabled={selected}
              onClick={choose}
              aria-label={`${action} · ${pin.title} phiên bản ${pin.versionLabel}`}
            >
              {selected ? <Check aria-hidden /> : <Plus aria-hidden />}
              {action}
            </Button>
          </div>
        )
      })}
      {cursor && (
        <Button type="button" variant="outline" onClick={() => setCursor(undefined)}>
          Trang đầu
        </Button>
      )}
      {nextCursor && (
        <Button type="button" variant="outline" onClick={() => setCursor(nextCursor)}>
          Tiếp theo
        </Button>
      )}
    </>
  )
}

export function CriteriaPicker({
  pins,
  change,
  disabled,
  known = [],
}: { disabled: boolean; known?: GoalCriterion[] } & Props) {
  const inputId = useId()
  const [view, setView] = useState<'shared' | 'personal'>()
  const [input, setInput] = useState('')
  const [id, setId] = useState('')
  const valid = /^[a-zA-Z0-9_-]+$/.test(input.trim())
  function lookup(value: string) {
    setView('personal')
    setInput(value)
    setId(value.trim())
  }
  return (
    <fieldset
      disabled={disabled}
      className="grid min-w-0 gap-3 border-y py-4 text-sm [overflow-wrap:anywhere]"
    >
      <legend className="pr-2 font-semibold">Tiêu chí ({pins.length})</legend>
      {!pins.length ? (
        <p className="text-muted-foreground">
          Chưa có tiêu chí đánh giá. Bạn vẫn có thể làm việc thủ công.
        </p>
      ) : (
        <p className="text-muted-foreground">
          Chỉ tiêu chí chính được đánh giá. Tiêu chí khám phá không ảnh hưởng đến kết quả.
        </p>
      )}
      {pins.map((pin) => (
        <div key={pin.criterionVersionId} className="grid gap-2 rounded-lg bg-muted p-3">
          <strong>{pin.title ?? 'Nội dung không còn khả dụng'}</strong>
          <span className="text-xs">
            {pin.scope === 'personal' ? `Cá nhân · ${pin.criterionId}` : 'Bộ chung'} · Phiên bản{' '}
            {pin.versionLabel}
            {!pin.selectable && ' · Đã ngừng cho chọn mới'}
          </span>
          <div className="flex flex-wrap items-center justify-between gap-1">
            <select
              className="filter"
              aria-label={`Vai trò của ${pin.title ?? pin.versionLabel}`}
              value={pin.role}
              onChange={(e) =>
                change(
                  pins.map((c) =>
                    c === pin
                      ? { ...c, role: e.target.value === 'target' ? 'target' : 'exploration' }
                      : c,
                  ),
                )
              }
            >
              <option value="target">Mục tiêu chính</option>
              <option value="exploration">Khám phá</option>
            </select>
            <Button
              type="button"
              size="sm"
              variant="ghost"
              aria-label={`Bỏ ${pin.title ?? pin.versionLabel}`}
              onClick={() => change(pins.filter((c) => c !== pin))}
            >
              <X aria-hidden />
              Bỏ
            </Button>
          </div>
          {pin.scope === 'personal' && (
            <Button type="button" variant="link" onClick={() => lookup(pin.criterionId)}>
              Xem các phiên bản
            </Button>
          )}
        </div>
      ))}
      <div className="flex flex-wrap gap-2">
        <Button
          type="button"
          size="sm"
          variant={view === 'shared' ? 'default' : 'outline'}
          aria-expanded={view === 'shared'}
          onClick={() => setView(view === 'shared' ? undefined : 'shared')}
        >
          Bộ tiêu chí chung
        </Button>
        <Button
          type="button"
          size="sm"
          variant={view === 'personal' ? 'default' : 'outline'}
          aria-expanded={view === 'personal'}
          onClick={() => setView(view === 'personal' ? undefined : 'personal')}
        >
          Cá nhân
        </Button>
      </div>
      {view === 'personal' && (
        <>
          {known.length > 0 && (
            <div className="grid gap-1">
              <strong>Từ mục tiêu đã xem trên trang này</strong>
              {known.map((c) => (
                <Button
                  type="button"
                  variant="outline"
                  className="h-auto justify-start whitespace-normal py-2 text-left"
                  key={c.criterionId}
                  onClick={() => lookup(c.criterionId)}
                >
                  {c.title} · {c.criterionId}
                </Button>
              ))}
            </div>
          )}
          <label htmlFor={inputId} className="grid gap-2">
            ID tiêu chí cá nhân
            <Input
              id={inputId}
              value={input}
              onChange={(e) => {
                setInput(e.target.value)
                setId('')
              }}
              onKeyDown={(e) => {
                if (e.key === 'Enter') {
                  e.preventDefault()
                  if (valid) lookup(input)
                }
              }}
            />
          </label>
          {input.trim() && !valid && (
            <p role="alert">ID chỉ gồm chữ cái không dấu, chữ số, dấu gạch ngang và gạch dưới.</p>
          )}
          <Button type="button" variant="secondary" disabled={!valid} onClick={() => lookup(input)}>
            Tra cứu phiên bản
          </Button>
        </>
      )}
      {view === 'shared' && <Versions pins={pins} change={change} />}
      {view === 'personal' && id && (
        <Versions key={id} pins={pins} change={change} personalId={id} />
      )}
    </fieldset>
  )
}
