import { Check, Plus, X } from 'lucide-react'
import { useState } from 'react'
import type { GoalCriterion } from '@/api/generated/uc01-goals'
import { type PublishedCriterion, useListPublishedCriteria } from '@/api/generated/uc07-catalog'
import {
  type PersonalCriterionVersion,
  useListPersonalCriteria,
} from '@/api/generated/uc11-personal-criteria'
import { env } from '@/app/config'
import { Facts } from '@/components/common'
import { Button } from '@/components/ui'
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
  const conditions: { ref: string; text: string; title?: string }[] =
    'content' in version ? version.content.conditions : version.conditions
  return (
    <details>
      <summary className="font-medium">Xem điều kiện và nguồn</summary>
      <div className="grid gap-3 pb-2">
        <ul className="grid gap-2">
          {conditions.map((c) => (
            <li key={c.ref}>
              <strong>
                {c.ref}
                {c.title && `. ${c.title}`}
              </strong>
              <p>{c.text}</p>
            </li>
          ))}
        </ul>
        {content ? (
          <Facts
            items={[
              ['Bối cảnh', content.goalContext],
              ['Minh chứng được chấp nhận', content.acceptedEvidence],
              ['Không thể kết luận', content.inferenceLimits],
              [
                'Nguồn',
                content.sources.map((source) => (
                  <span className="block" key={source.title + source.locator}>
                    {source.url?.startsWith('https://') ? (
                      <a className="underline" href={source.url} target="_blank" rel="noreferrer">
                        {source.title}
                      </a>
                    ) : (
                      source.title
                    )}
                    , {source.locator}
                  </span>
                )),
              ],
            ]}
          />
        ) : (
          'sources' in version && (
            <p className="text-muted-foreground">
              {version.sources.length
                ? `Nguồn bạn khai báo: ${version.sources.join('; ')}`
                : 'Do bạn tự đặt, không tương đương với bộ tiêu chí chung.'}
            </p>
          )
        )}
      </div>
    </details>
  )
}

function Versions({ pins, change, personal }: Props & { personal: boolean }) {
  const [cursor, setCursor] = useState<string>()
  const shared = useListPublishedCriteria({ cursor }, { query: { enabled: !personal } })
  const own = useListPersonalCriteria({ cursor, state: 'active' }, { query: { enabled: personal } })
  const query = personal ? own : shared
  if (query.isPending) return <p role="status">Đang tải tiêu chí…</p>
  if (query.isError)
    return (
      <div role="alert">
        Không tải được tiêu chí.
        <Button type="button" variant="link" onClick={() => void query.refetch()}>
          Thử lại
        </Button>
      </div>
    )
  const { nextCursor } = query.data
  const items: Version[] = query.data.items.map((row) =>
    'latestVersion' in row ? row.latestVersion : row,
  )
  return (
    <div className="grid gap-3">
      {!items.length && (
        <p className="text-muted-foreground">
          {personal ? (
            <>
              Bạn chưa có tiêu chí cá nhân.{' '}
              <a className="underline" href="/criteria?tab=personal">
                Tạo ở trang Bộ tiêu chí
              </a>
              , rồi quay lại chọn.
            </>
          ) : (
            'Chưa có tiêu chí nào được công bố.'
          )}
        </p>
      )}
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
          <div className="grid gap-1 rounded-xl border bg-card p-4" key={pin.criterionVersionId}>
            <div className="flex items-start justify-between gap-3">
              <div className="min-w-0">
                <strong>{pin.title}</strong>
                <span className="description">
                  {'code' in v ? `${v.content.domain}, ` : ''}phiên bản {pin.versionLabel}
                </span>
              </div>
              <Button
                type="button"
                size="sm"
                variant="outline"
                disabled={selected}
                onClick={choose}
                aria-label={`${action} · ${pin.title} phiên bản ${pin.versionLabel}`}
              >
                {selected ? <Check aria-hidden /> : <Plus aria-hidden />}
                {selected ? 'Đã chọn' : previous ? 'Đổi bản' : 'Chọn'}
              </Button>
            </div>
            <Description version={v} />
          </div>
        )
      })}
      {(cursor || nextCursor) && (
        <div className="flex gap-2">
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
        </div>
      )}
    </div>
  )
}

export function CriteriaPicker({ pins, change, disabled }: { disabled: boolean } & Props) {
  const [view, setView] = useState<'shared' | 'personal'>()
  return (
    <fieldset disabled={disabled} className="grid min-w-0 gap-3 [overflow-wrap:anywhere]">
      <legend className="mb-1 font-medium">Tiêu chí (không bắt buộc)</legend>
      <p className="text-muted-foreground">
        {pins.length
          ? 'AI chỉ đánh giá theo tiêu chí chính. Tiêu chí khám phá để tham khảo.'
          : 'Chọn tiêu chí để AI đánh giá minh chứng. Có thể thêm sau.'}
      </p>
      {pins.map((pin) => (
        <div
          key={pin.criterionVersionId}
          className="flex flex-wrap items-center gap-3 rounded-xl border bg-muted p-3 pl-4"
        >
          <div className="min-w-0 flex-1 basis-48">
            <strong>{pin.title ?? 'Nội dung không còn khả dụng'}</strong>
            <span className="description">
              {pin.scope === 'personal' ? 'Cá nhân' : 'Bộ chung'}, phiên bản {pin.versionLabel}
              {!pin.selectable && '. Đã ngừng cho chọn mới'}
            </span>
          </div>
          <select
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
            <option value="target">Tiêu chí chính</option>
            <option value="exploration">Khám phá</option>
          </select>
          <Button
            type="button"
            size="icon"
            variant="ghost"
            aria-label={`Bỏ ${pin.title ?? pin.versionLabel}`}
            onClick={() => change(pins.filter((c) => c !== pin))}
          >
            <X aria-hidden />
          </Button>
        </div>
      ))}
      <div className="segments">
        <button
          type="button"
          aria-pressed={view === 'shared'}
          aria-expanded={view === 'shared'}
          onClick={() => setView(view === 'shared' ? undefined : 'shared')}
        >
          Bộ tiêu chí chung
        </button>
        {env.VITE_ENABLE_PERSONAL_CRITERIA === 'true' && (
          <button
            type="button"
            aria-pressed={view === 'personal'}
            aria-expanded={view === 'personal'}
            onClick={() => setView(view === 'personal' ? undefined : 'personal')}
          >
            Cá nhân
          </button>
        )}
      </div>
      {view && <Versions key={view} pins={pins} change={change} personal={view === 'personal'} />}
    </fieldset>
  )
}
