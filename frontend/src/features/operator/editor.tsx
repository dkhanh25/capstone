import { useState } from 'react'
import type { CriterionDraftContent as Draft } from '@/api/generated/uc07-catalog'
import { Button, Input } from '@/components/ui'

const base: Draft = {
  title: '',
  domain: null,
  goalContext: null,
  taskDepth: null,
  conditions: [],
  examples: [],
  supportAnchors: null,
  prerequisites: [],
  optionalEnrichments: [],
  sources: [],
  acceptedEvidence: null,
  inferenceLimits: null,
  adaptationRationale: null,
}
const names = {
  domain: 'Lĩnh vực',
  goalContext: 'Bối cảnh mục tiêu',
  acceptedEvidence: 'Minh chứng chấp nhận',
  inferenceLimits: 'Giới hạn suy luận',
  adaptationRationale: 'Lý do điều chỉnh',
}
const anchors = {
  supported: 'Đủ minh chứng',
  partial: 'Một phần',
  insufficient: 'Chưa đủ',
  conflicting: 'Mâu thuẫn',
}
const lines = (v: string) =>
  v
    .split('\n')
    .map((s) => s.trim())
    .filter(Boolean)

export function Editor({
  initial = base,
  code,
  label,
  save,
}: {
  initial?: Draft
  code?: string
  label?: string
  save: (code: string, label: string, content: Draft) => void
}) {
  const [draft, set] = useState(initial)
  const [condition, add] = useState(() => initial.conditions.map(() => crypto.randomUUID()))
  const [example, more] = useState(() => initial.examples.map(() => crypto.randomUUID()))
  const [source, append] = useState(() => initial.sources.map(() => crypto.randomUUID()))
  return (
    <form
      className="grid min-w-0 gap-4"
      onSubmit={(e) => {
        e.preventDefault()
        const fields = new FormData(e.currentTarget)
        const read = (key: string) => String(fields.get(key) ?? '').trim()
        const content: Draft = {
          ...draft,
          title: read('title'),
          prerequisites: lines(read('prerequisites')),
          optionalEnrichments: lines(read('optionalEnrichments')),
          conditions: draft.conditions.filter((c) => c.title || c.text),
          examples: draft.examples.filter((c) => c.text),
          sources: draft.sources.filter((c) => c.title || c.locator),
          supportAnchors:
            draft.supportAnchors && Object.values(draft.supportAnchors).some(Boolean)
              ? draft.supportAnchors
              : null,
        }
        save(code ?? read('code'), label ?? read('version'), content)
      }}
    >
      {!code && (
        <label htmlFor="code">
          Mã tiêu chí
          <Input
            id="code"
            name="code"
            placeholder="SWE-TST-02"
            required
            pattern="[A-Z][A-Z0-9\-]{2,31}"
          />
        </label>
      )}
      {!label && (
        <label htmlFor="version">
          Nhãn phiên bản
          <Input
            id="version"
            name="version"
            placeholder="1.0"
            required
            pattern="[0-9]+([.][0-9]+)*"
          />
        </label>
      )}
      <label htmlFor="title">
        Tên tiêu chí
        <Input id="title" name="title" defaultValue={draft.title} required />
      </label>
      {Object.entries(names).map(([key, name]) => (
        <label key={key} htmlFor={key}>
          {name}
          <Input
            id={key}
            value={draft[key as keyof typeof names] ?? ''}
            onChange={(e) => set({ ...draft, [key]: e.target.value || null })}
          />
        </label>
      ))}
      <label>
        Độ sâu nhiệm vụ
        <select
          className="filter block"
          value={draft.taskDepth ?? ''}
          onChange={(e) =>
            set({ ...draft, taskDepth: (e.target.value || null) as Draft['taskDepth'] })
          }
        >
          <option value="">Chưa chọn</option>
          {['D1', 'D2', 'D3'].map((v) => (
            <option key={v}>{v}</option>
          ))}
        </select>
      </label>
      <label>
        Điều kiện tiên quyết, mỗi dòng một mục
        <textarea
          className="block w-full rounded-lg border p-2"
          name="prerequisites"
          defaultValue={draft.prerequisites.join('\n')}
        />
      </label>
      <label>
        Phần bổ sung, mỗi dòng một mục
        <textarea
          className="block w-full rounded-lg border p-2"
          name="optionalEnrichments"
          defaultValue={draft.optionalEnrichments.join('\n')}
        />
      </label>
      <h3 className="font-semibold">Mô tả mức hỗ trợ</h3>
      {Object.entries(anchors).map(([key, name]) => (
        <label key={key} htmlFor={key}>
          {name}
          <Input
            id={key}
            value={draft.supportAnchors?.[key as keyof typeof anchors] ?? ''}
            onChange={(e) =>
              set({
                ...draft,
                supportAnchors: {
                  supported: '',
                  partial: '',
                  insufficient: '',
                  conflicting: '',
                  ...draft.supportAnchors,
                  [key]: e.target.value,
                },
              })
            }
          />
        </label>
      ))}
      {draft.conditions.map((row, i) => (
        <fieldset className="grid min-w-0 gap-2 border-t pt-3" key={condition[i]}>
          <legend>Điều kiện {i + 1}</legend>
          {(['ref', 'title', 'text'] as const).map((key) => (
            <label key={key} htmlFor={`condition-${condition[i]}-${key}`}>
              {{ ref: 'Mã điều kiện', title: 'Tên điều kiện', text: 'Nội dung quan sát' }[key]}
              <Input
                id={`condition-${condition[i]}-${key}`}
                required
                value={row[key]}
                onChange={(e) =>
                  set({
                    ...draft,
                    conditions: draft.conditions.map((c) =>
                      c === row ? { ...row, [key]: e.target.value } : c,
                    ),
                  })
                }
              />
            </label>
          ))}
          <Button
            type="button"
            variant="outline"
            onClick={() => {
              add(condition.filter((_, idx) => idx !== i))
              set({ ...draft, conditions: draft.conditions.filter((c) => c !== row) })
            }}
          >
            Bỏ điều kiện {i + 1}
          </Button>
        </fieldset>
      ))}
      <Button
        type="button"
        variant="outline"
        onClick={() => {
          add([...condition, crypto.randomUUID()])
          set({
            ...draft,
            conditions: [
              ...draft.conditions,
              { ref: `R${draft.conditions.length + 1}`, title: '', text: '' },
            ],
          })
        }}
      >
        Thêm điều kiện
      </Button>
      {draft.examples.map((row, i) => (
        <fieldset className="grid min-w-0 gap-2 border-t pt-3" key={example[i]}>
          <legend>Ví dụ {i + 1}</legend>
          <select
            className="filter"
            aria-label="Loại ví dụ"
            value={row.kind}
            onChange={(e) =>
              set({
                ...draft,
                examples: draft.examples.map((c) =>
                  c === row ? { ...row, kind: e.target.value as typeof row.kind } : c,
                ),
              })
            }
          >
            <option value="sufficient">Đủ</option>
            <option value="missing">Thiếu</option>
            <option value="conflicting">Mâu thuẫn</option>
          </select>
          <label htmlFor={`example-${example[i]}`}>
            Nội dung ví dụ
            <Input
              id={`example-${example[i]}`}
              required
              value={row.text}
              onChange={(e) =>
                set({
                  ...draft,
                  examples: draft.examples.map((c) =>
                    c === row ? { ...row, text: e.target.value } : c,
                  ),
                })
              }
            />
          </label>
          <Button
            type="button"
            variant="outline"
            onClick={() => {
              more(example.filter((_, idx) => idx !== i))
              set({ ...draft, examples: draft.examples.filter((c) => c !== row) })
            }}
          >
            Bỏ ví dụ {i + 1}
          </Button>
        </fieldset>
      ))}
      <Button
        type="button"
        variant="outline"
        onClick={() => {
          more([...example, crypto.randomUUID()])
          set({ ...draft, examples: [...draft.examples, { kind: 'sufficient', text: '' }] })
        }}
      >
        Thêm ví dụ
      </Button>
      {draft.sources.map((row, i) => (
        <fieldset className="grid min-w-0 gap-2 border-t pt-3" key={source[i]}>
          <legend>Nguồn {i + 1}</legend>
          {(['title', 'url', 'version', 'accessedOn', 'locator', 'reuseStatus'] as const).map(
            (key) => (
              <label key={key} htmlFor={`source-${source[i]}-${key}`}>
                {
                  {
                    title: 'Tên nguồn',
                    url: 'Liên kết HTTPS',
                    version: 'Phiên bản nguồn',
                    accessedOn: 'Ngày truy cập',
                    locator: 'Vị trí trích dẫn',
                    reuseStatus: 'Quyền sử dụng',
                  }[key]
                }
                <Input
                  id={`source-${source[i]}-${key}`}
                  type={key === 'accessedOn' ? 'date' : key === 'url' ? 'url' : 'text'}
                  required={['title', 'locator', 'reuseStatus'].includes(key)}
                  value={row[key] ?? ''}
                  onChange={(e) =>
                    set({
                      ...draft,
                      sources: draft.sources.map((c) =>
                        c === row ? { ...row, [key]: e.target.value || null } : c,
                      ),
                    })
                  }
                />
              </label>
            ),
          )}
          <select
            className="filter"
            aria-label="Cách sử dụng nguồn"
            value={row.claim}
            onChange={(e) =>
              set({
                ...draft,
                sources: draft.sources.map((c) =>
                  c === row ? { ...row, claim: e.target.value as typeof row.claim } : c,
                ),
              })
            }
          >
            <option value="local_adaptation">Điều chỉnh nội bộ</option>
            <option value="source_backed">Theo nguồn</option>
          </select>
          <Button
            type="button"
            variant="outline"
            onClick={() => {
              append(source.filter((_, idx) => idx !== i))
              set({ ...draft, sources: draft.sources.filter((c) => c !== row) })
            }}
          >
            Bỏ nguồn {i + 1}
          </Button>
        </fieldset>
      ))}
      <Button
        type="button"
        variant="outline"
        onClick={() => {
          append([...source, crypto.randomUUID()])
          set({
            ...draft,
            sources: [
              ...draft.sources,
              {
                title: '',
                version: null,
                url: null,
                accessedOn: null,
                locator: '',
                reuseStatus: '',
                claim: 'local_adaptation',
              },
            ],
          })
        }}
      >
        Thêm nguồn
      </Button>
      <Button type="submit">Lưu bản nháp</Button>
    </form>
  )
}
