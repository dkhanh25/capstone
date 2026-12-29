import { useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { X } from 'lucide-react'
import { Dialog } from 'radix-ui'
import { useState } from 'react'
import { responseHeaders } from '@/api'
import { useGetCurrentSession } from '@/api/generated/uc00-accounts'
import {
  type CatalogVersion,
  type CriterionDraftContent,
  createCriterion,
  createCriterionVersion,
  getListPublishedCriteriaQueryKey,
  type PublishedCriterion,
  publishCriterionVersion,
  type ReviewOutcome,
  retireCriterionVersion,
  reviewCriterionDraft,
  updateCriterionDraft,
  useListPublishedCriteria,
} from '@/api/generated/uc07-catalog'
import { Facts, PageHeader } from '@/components/common'
import { ErrorState, LoadingState } from '@/components/feedback'
import { Button, Input } from '@/components/ui'
import { useIntent } from '@/lib/use-intent'
import { Editor } from './editor'

export function OperatorPage({ review = false }: { review?: boolean }) {
  const session = useGetCurrentSession()
  if (session.isPending) return <LoadingState />
  if (!session.data?.roles.includes('operator'))
    return <p role="alert">Bạn không có quyền quản trị bộ tiêu chí.</p>
  return <Workspace review={review} />
}
const phases = { draft: 'Bản nháp', published: 'Đã công bố', retired: 'Đã ngừng cho chọn mới' }
function Workspace({ review }: { review: boolean }) {
  const [reviewing, openReview] = useState(false)
  const [recorded, record] = useState(false)
  const client = useQueryClient()
  const intent = useIntent()
  const [cursor, page] = useState<string>()
  const list = useListPublishedCriteria({ cursor, limit: 5 })
  const [base, copy] = useState<PublishedCriterion>()
  const [version, set] = useState<CatalogVersion>()
  const [editing, edit] = useState(false)
  const [busy, wait] = useState(false)
  const [error, show] = useState('')
  const [blocked, block] = useState(false)
  const [confirm, ask] = useState(false)
  const tag = version && responseHeaders(version)?.etag
  const match = { 'If-Match': typeof tag === 'string' ? tag : '' }
  const approved = version?.validReview?.outcome === 'approved' ? version.validReview : undefined
  async function write(fn: () => Promise<CatalogVersion>, isReview = false) {
    if (busy || blocked) return
    wait(true)
    show('')
    try {
      const result = await fn()
      intent.clear()
      set(result)
      if (isReview && review) {
        openReview(false)
        record(true)
      }
      edit(false)
      ask(false)
      if (result.status !== 'draft')
        await client.invalidateQueries({ queryKey: getListPublishedCriteriaQueryKey() })
    } catch (e) {
      const status = isAxiosError(e) ? e.response?.status : 0
      const code = isAxiosError(e) ? e.response?.data?.code : ''
      const fields = isAxiosError(e)
        ? e.response?.data?.errors?.map((item: { pointer: string }) => item.pointer).join(', ')
        : ''
      if (status === 403 || status === 412) block(true)
      show(
        status === 403
          ? 'Bạn không còn quyền quản trị.'
          : status === 412
            ? 'Bản nháp đã thay đổi. Không thể tiếp tục với bản cũ.'
            : code === 'catalog_review_required'
              ? 'Cần duyệt lại nội dung hiện tại.'
              : code === 'catalog_identity_exists'
                ? 'Mã hoặc nhãn phiên bản đã tồn tại.'
                : status === 422
                  ? `Kiểm tra các trường còn thiếu hoặc chưa hợp lệ. ${fields ?? ''}`
                  : 'Chưa xác nhận được thay đổi. Thử lại với cùng nội dung.',
      )
    } finally {
      wait(false)
    }
  }
  function save(code: string, versionLabel: string, content: CriterionDraftContent) {
    if (version)
      return void write(() => updateCriterionDraft(version.criterionVersionId, { content }, match))
    const headers = {
      'Idempotency-Key': intent.key([base?.criterionId, code, versionLabel, content]),
    }
    return void write(() =>
      base
        ? createCriterionVersion(base.criterionId, { versionLabel, content }, headers)
        : createCriterion({ code, versionLabel, content }, headers),
    )
  }
  function start(item?: PublishedCriterion) {
    intent.clear()
    copy(item)
    set(undefined)
    edit(true)
    ask(false)
    show('')
    block(false)
  }
  const form = version && (
    <form
      className="grid gap-3"
      onSubmit={(e) => {
        e.preventDefault()
        const f = new FormData(e.currentTarget)
        const data = {
          outcome: f.get('outcome') as ReviewOutcome,
          reviewerRole: String(f.get('role')).trim(),
          note: String(f.get('note')).trim(),
        }
        void write(
          () =>
            reviewCriterionDraft(version.criterionVersionId, data, {
              ...match,
              'Idempotency-Key': intent.key([version.criterionVersionId, tag, data]),
            }),
          true,
        )
      }}
    >
      <label htmlFor="review-role">
        Vai trò người rà soát
        <Input id="review-role" name="role" required />
      </label>
      <label htmlFor="review-note">
        Nhận xét
        <textarea
          className="mt-2 block min-h-24 w-full rounded-lg border bg-card p-3"
          id="review-note"
          name="note"
          required
        />
      </label>
      <select className="filter" name="outcome" aria-label="Kết luận">
        <option value="changes_requested">Yêu cầu sửa</option>
        <option value="approved">Duyệt nội dung</option>
      </select>
      {review ? (
        <>
          <p className="rounded-lg bg-muted p-4">Thao tác rà soát chưa công bố bản nháp.</p>
          <div className="flex justify-end gap-2">
            <Dialog.Close asChild>
              <Button variant="outline" type="button">
                Hủy
              </Button>
            </Dialog.Close>
            <Button type="submit">Rà soát {version.versionLabel}</Button>
          </div>
        </>
      ) : (
        <Button type="submit">Lưu rà soát</Button>
      )}
    </form>
  )
  const reviewForm = !review ? (
    form
  ) : (
    <Dialog.Root
      open={reviewing}
      onOpenChange={(v) => {
        if (!busy) openReview(v)
      }}
    >
      <Dialog.Trigger asChild>
        <Button>Rà soát bản nháp</Button>
      </Dialog.Trigger>
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 z-50 bg-black/30 backdrop-blur-sm" />
        <Dialog.Content
          aria-describedby={undefined}
          className="fixed top-1/2 left-1/2 z-50 grid w-[calc(100%-28px)] max-w-lg max-h-[90dvh] overflow-auto -translate-1/2 gap-4 rounded-[14px] bg-card p-5 md:p-6"
        >
          <div className="flex items-center justify-between border-b pb-4">
            <Dialog.Title>Rà soát bản nháp</Dialog.Title>
            <Dialog.Close disabled={busy} aria-label="Đóng">
              <X size={18} />
            </Dialog.Close>
          </div>
          <p className="rounded bg-[#fceadf] p-2 text-ring">
            {version?.code} · Bản nháp {version?.versionLabel}
          </p>
          <strong>{version?.content.title}</strong>
          <fieldset disabled={busy || blocked || !tag}>{form}</fieldset>
          {error && <p role="alert">{error}</p>}
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
  return (
    <>
      {recorded && (
        <Dialog.Root open onOpenChange={record}>
          <Dialog.Portal>
            <Dialog.Overlay className="fixed inset-0 z-50 bg-black/30 backdrop-blur-sm" />
            <Dialog.Content
              aria-describedby={undefined}
              className="fixed top-1/2 left-1/2 z-50 grid w-[calc(100%-28px)] max-w-lg -translate-1/2 gap-5 rounded-[14px] bg-card p-5 md:p-6"
            >
              <div className="flex items-center justify-between border-b pb-4">
                <Dialog.Title>Đã ghi rà soát</Dialog.Title>
                <Dialog.Close aria-label="Đóng">
                  <X size={18} />
                </Dialog.Close>
              </div>
              <p className="rounded-lg bg-[#e7efe4] p-4 text-[#35543b]">
                Đã lưu nhận xét cho bản nháp {version?.versionLabel}. Bản nháp chưa được công bố.
              </p>
              <Dialog.Close asChild>
                <Button className="justify-self-start">Về bộ tiêu chí</Button>
              </Dialog.Close>
            </Dialog.Content>
          </Dialog.Portal>
        </Dialog.Root>
      )}
      <PageHeader title="Quản trị bộ tiêu chí" />
      <div className="grid max-w-3xl gap-4 [overflow-wrap:anywhere]">
        <p>
          Chỉ phiên bản đã công bố mới được chọn cho mục tiêu. Hãy hoàn tất bản nháp trong phiên này
          vì chưa thể tìm lại bản nháp sau khi rời trang.
        </p>
        {!editing && !version && (
          <section className="panel grid gap-4">
            <Button className="justify-self-start" onClick={() => start()}>
              Tạo tiêu chí chung
            </Button>
            {list.isError ? (
              <ErrorState retry={() => void list.refetch()} />
            ) : !list.data ? (
              <LoadingState />
            ) : (
              <>
                {list.data.items.map((item) => (
                  <div
                    key={item.criterionVersionId}
                    className="grid justify-items-start gap-2 border-t pt-3"
                  >
                    <h2>{item.content.title}</h2>
                    <p>
                      {item.code}, phiên bản {item.versionLabel}
                    </p>
                    <Button variant="outline" onClick={() => start(item)}>
                      Tạo phiên bản mới
                    </Button>
                  </div>
                ))}
                {cursor && (
                  <Button variant="outline" onClick={() => page(undefined)}>
                    Trang đầu
                  </Button>
                )}
                {list.data.nextCursor && (
                  <Button onClick={() => page(list.data.nextCursor ?? undefined)}>Tiếp theo</Button>
                )}
              </>
            )}
          </section>
        )}
        {(editing || version) && (
          <section className="panel grid gap-4">
            <h2>
              {version
                ? `${version.code} · ${version.versionLabel} · ${phases[version.status]}`
                : base
                  ? `Phiên bản mới · ${base.code}`
                  : 'Tiêu chí mới'}
            </h2>
            <fieldset
              disabled={busy || blocked || (!!version && !tag)}
              className="grid min-w-0 gap-4"
            >
              {editing ? (
                <Editor
                  initial={version?.content ?? base?.content}
                  code={version?.code ?? base?.code}
                  label={version?.versionLabel}
                  save={save}
                />
              ) : (
                version && (
                  <>
                    <Summary content={version.content} />
                    {version.validReview && (
                      <p>
                        {approved ? 'Đã duyệt' : 'Yêu cầu sửa'} · {version.validReview.reviewerName}{' '}
                        · {version.validReview.reviewerRole} · {version.validReview.note}
                      </p>
                    )}
                    {version.status === 'draft' && (
                      <>
                        <Button
                          variant="outline"
                          onClick={() => {
                            show('')
                            edit(true)
                          }}
                        >
                          Sửa bản nháp
                        </Button>
                        {approved ? (
                          <Button
                            onClick={() =>
                              void write(() =>
                                publishCriterionVersion(
                                  version.criterionVersionId,
                                  { reviewId: approved.id },
                                  match,
                                ),
                              )
                            }
                          >
                            Công bố phiên bản
                          </Button>
                        ) : (
                          reviewForm
                        )}
                      </>
                    )}
                    {version.status === 'published' &&
                      (confirm ? (
                        <>
                          <p>Mục tiêu cũ vẫn giữ phiên bản này.</p>
                          <Button
                            onClick={() =>
                              void write(() =>
                                retireCriterionVersion(version.criterionVersionId, match),
                              )
                            }
                          >
                            Xác nhận ngừng
                          </Button>
                          <Button variant="outline" onClick={() => ask(false)}>
                            Hủy
                          </Button>
                        </>
                      ) : (
                        <Button onClick={() => ask(true)}>Ngừng cho chọn mới</Button>
                      ))}
                  </>
                )
              )}
            </fieldset>
            {error && <p role="alert">{error}</p>}
            {version && !tag && <p role="alert">Thiếu mã phiên bản để tiếp tục.</p>}
            <Button
              variant="outline"
              disabled={busy}
              onClick={() => {
                edit(false)
                set(undefined)
                show('')
                ask(false)
                block(false)
              }}
            >
              Về danh sách
            </Button>
          </section>
        )}
      </div>
    </>
  )
}
const examples = { sufficient: 'đầy đủ', missing: 'còn thiếu', conflicting: 'mâu thuẫn' }
function Summary({ content: c }: { content: CriterionDraftContent }) {
  return (
    <div className="grid gap-4">
      <h3 className="text-xl font-semibold">{c.title}</h3>
      <Facts
        items={[
          ['Lĩnh vực', c.domain],
          ['Độ sâu nhiệm vụ', c.taskDepth],
          ['Bối cảnh', c.goalContext],
          ...c.conditions.map((v): [string, string] => [`${v.ref}. ${v.title}`, v.text]),
          ['Điều kiện tiên quyết', c.prerequisites.join('; ')],
          ['Mở rộng tùy chọn', c.optionalEnrichments.join('; ')],
          ['Minh chứng được chấp nhận', c.acceptedEvidence],
          ['Không thể kết luận', c.inferenceLimits],
          ['Khi đủ minh chứng', c.supportAnchors?.supported],
          ['Khi có một phần', c.supportAnchors?.partial],
          ['Khi chưa đủ', c.supportAnchors?.insufficient],
          ['Khi mâu thuẫn', c.supportAnchors?.conflicting],
          ...c.examples.map((v, i): [string, string] => [
            `Ví dụ ${i + 1}: ${examples[v.kind]}`,
            v.text,
          ]),
          ...c.sources.map((v, i): [string, string] => [
            `Nguồn ${i + 1}`,
            [v.title, v.url, v.version, v.locator, v.accessedOn, v.reuseStatus]
              .filter(Boolean)
              .join('; '),
          ]),
          ['Lý do điều chỉnh', c.adaptationRationale],
        ]}
      />
    </div>
  )
}
