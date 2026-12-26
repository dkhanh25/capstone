import { z } from 'zod'
export const goalSearch = z.object({
  goalId: z
    .string()
    .regex(/^[a-zA-Z0-9_-]+$/)
    .optional()
    .catch(undefined),
  state: z.enum(['active', 'paused', 'closed']).optional().catch(undefined),
  cursor: z.string().optional().catch(undefined),
})
export type Search = z.infer<typeof goalSearch>
export const goalParams = ({ state, cursor }: Search) => ({ state, cursor, limit: 5 })
