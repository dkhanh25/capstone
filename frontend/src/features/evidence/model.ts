import { z } from 'zod'
import { SourceKind } from '@/api/generated/uc02-evidence'
export const kinds: Record<SourceKind, string> = {
  project: 'Dự án',
  coursework: 'Bài tập môn học',
  practice: 'Thực hành',
  note: 'Ghi chú',
  task_response: 'Bài làm',
  reflection: 'Tự phản ánh',
  reported_opinion: 'Ý kiến được thuật lại',
}
export const evidenceSearch = z.object({
  goalId: z
    .string()
    .regex(/^[A-Za-z0-9_-]+$/)
    .optional()
    .catch(undefined),
  sourceKind: z.enum(SourceKind).optional().catch(undefined),
  inUse: z.boolean().optional().catch(undefined),
  cursor: z.string().min(1).optional().catch(undefined),
})
export type Search = z.infer<typeof evidenceSearch>
export const params = ({ sourceKind, inUse, cursor }: Search) => ({
  sourceKind,
  inUse,
  cursor,
  limit: 8,
})
