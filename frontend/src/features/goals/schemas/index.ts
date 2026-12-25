import { z } from 'zod'
export const goalSearch = z.object({
  state: z.enum(['active', 'paused', 'closed']).optional().catch(undefined),
  cursor: z.string().optional().catch(undefined),
})
export type Search = z.infer<typeof goalSearch>
export const goalParams = (search: Search) => ({ ...search, limit: 5 })
