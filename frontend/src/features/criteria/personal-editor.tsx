import { useForm, useStore } from '@tanstack/react-form'
import { useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { useState } from 'react'
import { z } from 'zod'
import {
  getListPersonalCriteriaQueryKey,
  getListPersonalCriterionVersionsQueryKey,
  type PersonalCriterionVersion,
  useCreatePersonalCriterion,
  useCreatePersonalCriterionVersion,
  useListPersonalCriterionVersions,
} from '@/api/generated/uc11-personal-criteria'
import { FormTextField } from '@/components/forms'
import { Button } from '@/components/ui'
import { useIntent } from '@/lib/use-intent'

const text = z.string().trim().min(1)
const schema = z.object({ title: text, conditions: z.array(text).min(1), sources: z.array(text) })
type Props = {
  initial?: PersonalCriterionVersion
  close: (value?: PersonalCriterionVersion) => void
}
export function PersonalEditor({ initial, close }: Props) {
  const [base, setBase] = useState(initial)
  const [checked, check] = useState(false)
  const intent = useIntent()
  const client = useQueryClient()
  const create = useCreatePersonalCriterion()
  const append = useCreatePersonalCriterionVersion()
  const latest = useListPersonalCriterionVersions(
    initial?.id ?? '',
    { limit: 1 },
    { query: { enabled: false } },
  )
  const mutation = initial ? append : create
  const code = mutation.error?.response?.data.code
  const conflict = code === 'criterion_changed'
  const form = useForm({
    defaultValues: {
      title: initial?.title ?? '',
      conditions: initial?.conditions.map((c) => c.text) ?? [''],
      sources: initial?.sources ?? ([] as string[]),
    },
    onSubmit: async ({ value }) => {
      check(true)
      const parsed = schema.safeParse(value)
      if (!parsed.success || conflict || mutation.isPending) return
      const headers = { 'Idempotency-Key': intent.key([base?.versionId, parsed.data]) }
      try {
        const saved = base
          ? await append.mutateAsync({
              id: base.id,
              data: { ...parsed.data, expectedVersionId: base.versionId },
              headers,
            })
          : await create.mutateAsync({ data: parsed.data, headers })
        await Promise.all([
          client.invalidateQueries({
            queryKey: getListPersonalCriterionVersionsQueryKey(saved.id),
          }),
          client.invalidateQueries({ queryKey: getListPersonalCriteriaQueryKey() }),
        ])
        close(saved)
      } catch (err) {
        if (base && isAxiosError(err) && err.response?.data?.code === 'criterion_changed')
          await latest.refetch()
      }
    },
  })
  const values = useStore(form.store, (s) => s.values)
  const current = latest.isSuccess && !latest.isFetching ? latest.data.items[0] : undefined
  return (
    <form
      className="panel grid min-w-0 gap-4"
      onSubmit={(e) => {
        e.preventDefault()
        void form.handleSubmit()
      }}
    >
      <h2>{base ? 'Tạo phiên bản mới' : 'Tạo tiêu chí cá nhân'}</h2>
      <p>
        {base
          ? `Dựa trên bản ${base.versionNo}. Mục tiêu vẫn giữ phiên bản đã gắn.`
          : 'Tiêu chí chỉ thuộc về bạn. Hãy mô tả điều có thể quan sát hoặc kiểm tra.'}
      </p>
      <fieldset disabled={mutation.isPending} className="grid max-w-2xl min-w-0 gap-4">
        <FormTextField
          label="Tên tiêu chí"
          value={values.title}
          onChange={(s) => form.setFieldValue('title', s)}
          error={checked && !values.title.trim() ? 'Nhập tên tiêu chí.' : undefined}
        />
        {(['conditions', 'sources'] as const).map((k) => {
          const isCondition = k === 'conditions'
          const label = isCondition ? 'Điều kiện' : 'Nguồn'
          return (
            <div key={k} className="grid min-w-0 gap-3">
              {values[k].map((entry, i) => (
                <div key={label + String(i + 1)} className="grid min-w-0 gap-1">
                  <FormTextField
                    label={`${label} ${i + 1}`}
                    value={entry}
                    multiline={isCondition}
                    onChange={(s) =>
                      form.setFieldValue(
                        k,
                        values[k].map((v, n) => (n === i ? s : v)),
                      )
                    }
                    error={
                      checked && !entry.trim()
                        ? isCondition
                          ? 'Nhập điều kiện quan sát được.'
                          : 'Nhập nguồn hoặc bỏ dòng này.'
                        : undefined
                    }
                  />
                  {(!isCondition || values[k].length > 1) && (
                    <Button
                      className="justify-self-end"
                      type="button"
                      variant="outline"
                      onClick={() =>
                        form.setFieldValue(
                          k,
                          values[k].filter((_, n) => n !== i),
                        )
                      }
                    >
                      Bỏ {label.toLocaleLowerCase('vi')} {i + 1}
                    </Button>
                  )}
                </div>
              ))}
              {!isCondition && !values.sources.length && (
                <p className="text-muted-foreground">Chưa khai báo nguồn (không bắt buộc).</p>
              )}
              <Button
                type="button"
                variant="outline"
                className="justify-self-start"
                onClick={() => form.setFieldValue(k, [...values[k], ''])}
              >
                Thêm {label.toLocaleLowerCase('vi')}
              </Button>
            </div>
          )
        })}
        {conflict ? (
          <div className="grid gap-2 rounded-lg bg-muted p-3">
            <p role="alert">Đã có phiên bản mới. So sánh trước khi lưu bản tiếp theo.</p>
            {current ? (
              <>
                <strong>
                  Bản {current.versionNo}: {current.title}
                </strong>
                {current.conditions.map((c) => (
                  <p key={c.ref}>
                    {c.ref}. {c.text}
                  </p>
                ))}
                <p>{current.sources.join(' · ') || 'Do bạn định nghĩa.'}</p>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => {
                    setBase(current)
                    append.reset()
                  }}
                >
                  Giữ nội dung và dùng bản mới làm mốc
                </Button>
              </>
            ) : (
              <Button
                type="button"
                disabled={latest.isFetching}
                onClick={() => void latest.refetch()}
              >
                Tải lại phiên bản
              </Button>
            )}
          </div>
        ) : (
          mutation.isError && (
            <p role="alert">
              {code === 'invalid_criterion'
                ? 'Kiểm tra tên, điều kiện và nguồn.'
                : code === 'resource_not_found'
                  ? 'Tiêu chí không khả dụng.'
                  : 'Chưa xác nhận được kết quả lưu. Thử lại với cùng nội dung.'}
            </p>
          )
        )}
        <div className="flex flex-wrap gap-2">
          <Button type="submit" disabled={conflict || mutation.isPending}>
            {base ? 'Lưu phiên bản' : 'Lưu tiêu chí'}
          </Button>
          <Button type="button" variant="outline" onClick={() => close()}>
            Hủy
          </Button>
        </div>
      </fieldset>
    </form>
  )
}
