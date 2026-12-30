import { useForm, useStore } from '@tanstack/react-form'
import { useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { useEffect, useRef, useState } from 'react'
import { z } from 'zod'
import { fieldErrors } from '@/api'
import { getListGoalsQueryKey } from '@/api/generated/uc01-goals'
import {
  type CreateEvidence,
  type Evidence,
  type EvidenceRevision,
  getListEvidenceQueryKey,
  getListEvidenceRevisionsQueryKey,
  SourceKind,
  useCreateEvidence,
  useListEvidenceRevisions,
  useUpdateEvidence,
} from '@/api/generated/uc02-evidence'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { ModalBody, ModalContent, ModalFooter } from '@/components/ui/modal'
import { Sheet } from '@/components/ui/sheet'
import { kinds } from '../../model'
import { evidenceModal } from './evidence-modal'

const schema = z.object({
  title: z.string().trim().min(1, 'Nhập tiêu đề.'),
  text: z
    .string()
    .refine((v) => !!v.trim(), 'Nhập nội dung.')
    .refine((v) => Array.from(v).length <= 20000, 'Nội dung vượt quá 20.000 ký tự.'),
  contribution: z.string(),
  sourceRef: z.string(),
  referenceUrl: z
    .string()
    .trim()
    .refine(
      (v) => !v || (/^https:\/\/\S+$/.test(v) && Array.from(v).length <= 2048),
      'Nhập liên kết HTTPS tối đa 2.048 ký tự.',
    ),
  observedAt: z
    .string()
    .refine(
      (v) =>
        !v ||
        (z.iso.date().safeParse(v).success &&
          v <= new Date(Date.now() + 14 * 3600000).toISOString().slice(0, 10)),
      'Chọn ngày hợp lệ, không ở tương lai.',
    ),
})
const fields = [
  ['title', 'Tên minh chứng'],
  ['text', 'Nội dung hoặc đoạn trích'],
  ['contribution', 'Đóng góp của bạn (tùy chọn)'],
  ['sourceRef', 'Nguồn hoặc người nhận xét'],
  ['observedAt', 'Ngày thực hiện'],
  ['referenceUrl', 'Liên kết tham khảo'],
] as const
function draft(r?: EvidenceRevision) {
  return {
    title: r?.title ?? '',
    text: r?.text ?? '',
    contribution: r?.contribution ?? '',
    sourceRef: r?.sourceRef ?? '',
    observedAt: r?.observedAt ?? '',
    referenceUrl: r?.referenceUrl ?? '',
  }
}
export function EvidenceEditor({
  goalId,
  initial,
  close,
}: {
  goalId: string
  initial?: Evidence
  close: (saved?: Evidence) => void
}) {
  const client = useQueryClient()
  const [kind, setKind] = useState<SourceKind>(initial?.sourceKind ?? 'project')
  const [references, showReferences] = useState(!!initial)
  const [base, setBase] = useState(initial)
  const [latest, setLatest] = useState<Evidence>()
  const intent = useRef<{ body: string; key: string } | null>(null)
  const create = useCreateEvidence()
  const update = useUpdateEvidence()
  const refresh = useListEvidenceRevisions(initial?.id ?? '', undefined, {
    query: { enabled: false },
  })
  const mutation = initial ? update : create
  const problem = mutation.error?.response?.data
  const conflict = problem?.status === 412
  const denied =
    [401, 403, 404].includes(problem?.status ?? 0) ||
    [401, 403, 404].includes(refresh.error?.response?.status ?? 0)
  const errors = problem?.status === 422 ? fieldErrors(problem) : {}
  async function compare() {
    const read = await refresh.refetch()
    const current = read.data?.items[0]
    if (read.isSuccess && current)
      setLatest({
        id: read.data.id,
        etag: read.data.etag,
        sourceKind: read.data.sourceKind,
        current,
      })
  }
  const form = useForm({
    defaultValues: draft(initial?.current),
    validators: { onSubmit: schema },
    onSubmit: async ({ value }) => {
      if (conflict || denied) return
      const values = {
        title: value.title.trim(),
        text: value.text,
        contribution: value.contribution.trim() || null,
        sourceRef: value.sourceRef.trim() || null,
        observedAt: value.observedAt || null,
        referenceUrl: value.referenceUrl.trim() || null,
      }
      let saved: Evidence
      try {
        if (base) {
          if (fields.every(([key]) => values[key] === base.current[key])) return
          saved = await update.mutateAsync({
            id: base.id,
            data: values,
            headers: { 'If-Match': base.etag },
          })
        } else {
          const data: CreateEvidence = { ...values, sourceKind: kind }
          const body = JSON.stringify(data)
          if (intent.current?.body !== body) intent.current = { body, key: crypto.randomUUID() }
          saved = await create.mutateAsync({
            id: goalId,
            data,
            headers: { 'Idempotency-Key': intent.current.key },
          })
        }
      } catch (error) {
        if (isAxiosError(error) && error.response?.status === 412) await compare()
        return
      }
      await Promise.all([
        client.invalidateQueries({ queryKey: getListEvidenceQueryKey(goalId) }),
        client.invalidateQueries({ queryKey: getListEvidenceRevisionsQueryKey(saved.id) }),
        client.invalidateQueries({ queryKey: getListGoalsQueryKey() }),
        client.invalidateQueries({
          predicate: ({ queryKey }) =>
            String(queryKey[0]).endsWith('/mapping-proposals') ||
            String(queryKey[0]).endsWith('/assessments') ||
            String(queryKey[0]).endsWith('/gaps'),
        }),
      ])
      close(saved)
    },
  })
  const pending = useStore(form.store, (s) => s.isSubmitting)
  const attempts = useStore(form.store, (s) => s.submissionAttempts)
  const values = useStore(form.store, (s) => s.values)
  const opener = useRef<HTMLElement | null>(null)
  const element = useRef<HTMLFormElement>(null)
  useEffect(() => {
    if (attempts && !pending && (!problem || problem.status === 422))
      element.current?.querySelector<HTMLElement>('[aria-invalid=true]')?.focus()
  }, [attempts, pending, problem])
  function resolve(server: Evidence, keep: boolean) {
    const next = draft(server.current)
    const original = draft(base?.current)
    if (keep) for (const [key] of fields) if (values[key] !== original[key]) next[key] = values[key]
    form.reset(next, { keepDefaultValues: true })
    setBase(server)
    setLatest(undefined)
    update.reset()
  }
  function dismiss() {
    if (form.state.isSubmitting) return
    if (conflict || denied || base !== initial)
      void client.invalidateQueries({ queryKey: getListEvidenceQueryKey(goalId) })
    close()
  }
  return (
    <Sheet
      open
      onOpenChange={(open) => {
        if (!open) dismiss()
      }}
    >
      <ModalContent
        title={base ? 'Chỉnh sửa minh chứng' : 'Thêm minh chứng'}
        description={
          base ? 'Lưu thành phiên bản mới. Đánh giá dùng bản trước sẽ cần xem lại.' : undefined
        }
        className={evidenceModal}
        onOpenAutoFocus={() => {
          if (document.activeElement instanceof HTMLElement) opener.current = document.activeElement
        }}
        onCloseAutoFocus={(event) => {
          event.preventDefault()
          opener.current?.focus()
        }}
        onInteractOutside={(e) => e.preventDefault()}
        onEscapeKeyDown={(e) => {
          if (form.state.isDirty) e.preventDefault()
        }}
      >
        {denied ? (
          <ModalBody>
            <p role="alert">Minh chứng không khả dụng.</p>
          </ModalBody>
        ) : (
          <form
            ref={element}
            className="flex min-h-0 flex-1 flex-col"
            onSubmit={(e) => {
              e.preventDefault()
              if (!form.state.isSubmitting) void form.handleSubmit()
            }}
          >
            <ModalBody className="gap-[18px] pt-[18px] pb-3 max-sm:px-[18px]">
              <fieldset
                className="grid min-w-0 gap-[18px] text-[13px] [&_input]:h-11 [&_input]:border-border [&_label]:text-[13px] [&_textarea]:h-[118px] [&_textarea]:border-border"
                disabled={pending}
              >
                {fields.map(([key, label]) => (
                  <form.Field key={key} name={key}>
                    {(field) => (
                      <>
                        {key === 'text' && (
                          <>
                            <label className="grid content-start gap-2 font-medium">
                              Loại nguồn
                              <select
                                className="filter h-11 w-full"
                                disabled={!!base}
                                value={kind}
                                onChange={(e) => {
                                  setKind(e.target.value as SourceKind)
                                  if (e.target.value === 'reported_opinion') showReferences(true)
                                  create.reset()
                                }}
                              >
                                {Object.values(SourceKind).map((k) => (
                                  <option value={k} key={k}>
                                    {kinds[k]}
                                  </option>
                                ))}
                              </select>
                            </label>
                            {kind === 'reported_opinion' && (
                              <p className="rounded-lg bg-muted p-3">
                                Ý kiến do bạn thuật lại, chưa xác minh với người nhận xét. Không gửi
                                thông báo cho họ.
                              </p>
                            )}
                          </>
                        )}
                        <div
                          hidden={
                            ['sourceRef', 'observedAt', 'referenceUrl'].includes(key) &&
                            !references &&
                            !field.state.meta.errors.length &&
                            !errors[key]
                          }
                        >
                          <FormTextField
                            name={key}
                            label={label}
                            type={key === 'observedAt' ? 'date' : 'text'}
                            multiline={key === 'text'}
                            value={field.state.value}
                            onChange={(v) => {
                              if (mutation.isError && !conflict) mutation.reset()
                              field.handleChange(v)
                            }}
                            onBlur={field.handleBlur}
                            error={field.state.meta.errors[0]?.message ?? errors[key]}
                          />
                          {key === 'text' && Array.from(field.state.value).length >= 18000 && (
                            <p className="text-right text-xs text-muted-foreground">
                              {Array.from(field.state.value).length} / 20.000 ký tự
                            </p>
                          )}
                          {key === 'referenceUrl' && (
                            <p className="text-xs text-muted-foreground">
                              Bắt đầu bằng https://. Liên kết chỉ được lưu lại, AI không mở ra đọc.
                            </p>
                          )}
                        </div>
                      </>
                    )}
                  </form.Field>
                ))}
              </fieldset>
              {!base && (
                <p className="text-[13px] text-muted-foreground">
                  Bản thảo chỉ lưu trong phiên này. Bạn tự chọn phiên bản để phân tích.
                </p>
              )}
              {conflict ? (
                <div className="grid gap-3 rounded-lg bg-muted p-4 [overflow-wrap:anywhere]">
                  <p role="alert">Đã có thay đổi ở phiên khác. Bản nháp của bạn vẫn ở trên.</p>
                  {latest ? (
                    <>
                      <strong>Bản mới nhất, bản {latest.current.revisionNo}</strong>
                      {fields.map(([key, label]) => (
                        <div key={key}>
                          <strong>{label}</strong>
                          <p className="whitespace-pre-wrap">{latest.current[key] ?? 'Chưa rõ'}</p>
                        </div>
                      ))}
                      <Button type="button" onClick={() => resolve(latest, true)}>
                        Giữ phần tôi đã sửa
                      </Button>
                      <Button
                        type="button"
                        variant="outline"
                        onClick={() => resolve(latest, false)}
                      >
                        Dùng bản mới nhất
                      </Button>
                    </>
                  ) : (
                    <Button
                      type="button"
                      disabled={refresh.isFetching}
                      onClick={() => void compare()}
                    >
                      Tải lại bản mới nhất
                    </Button>
                  )}
                </div>
              ) : (
                mutation.isError && (
                  <p role="alert" className="text-destructive">
                    {problem?.status === 422
                      ? 'Kiểm tra thông tin đã nhập.'
                      : problem?.status === 409
                        ? 'Yêu cầu bị trùng. Hãy kiểm tra danh sách trước khi tạo lại.'
                        : 'Chưa xác nhận được kết quả. Thử lại với nội dung hiện tại.'}
                  </p>
                )
              )}
            </ModalBody>
            <ModalFooter className="border-0 pt-2 max-sm:px-[18px]">
              <Button type="button" variant="outline" disabled={pending} onClick={dismiss}>
                Hủy
              </Button>
              <Button
                type="submit"
                disabled={
                  pending ||
                  conflict ||
                  problem?.status === 409 ||
                  (!!base && fields.every(([key]) => values[key] === draft(base.current)[key]))
                }
              >
                {pending ? 'Đang lưu…' : 'Lưu minh chứng'}
              </Button>
              {!base && (
                <div className="mt-2 grid w-full gap-4 sm:justify-items-start">
                  <Button
                    className="h-11 sm:w-[330px]"
                    type="button"
                    variant="outline"
                    disabled={pending}
                    onClick={() => {
                      setKind('reported_opinion')
                      showReferences(true)
                      create.reset()
                      element.current?.querySelector('select')?.focus()
                    }}
                  >
                    Ghi ý kiến được thuật lại
                  </Button>
                  <Button
                    className="h-11 sm:w-[370px]"
                    type="button"
                    variant="outline"
                    disabled={pending}
                    aria-expanded={references}
                    onClick={() => {
                      showReferences(!references)
                      if (!references)
                        requestAnimationFrame(() =>
                          element.current
                            ?.querySelector<HTMLInputElement>('input[name="sourceRef"]')
                            ?.focus(),
                        )
                    }}
                  >
                    Loại nguồn và tham chiếu
                  </Button>
                </div>
              )}
            </ModalFooter>
          </form>
        )}
      </ModalContent>
    </Sheet>
  )
}
