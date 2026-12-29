import { createEnv } from '@t3-oss/env-core'
import { z } from 'zod'
export const env = createEnv({
  clientPrefix: 'VITE_',
  client: {
    VITE_ENABLE_REMINDERS: z
      .enum(['true', 'false'])
      .default(['mock', 'test'].includes(import.meta.env.MODE) ? 'true' : 'false'),
    VITE_ENABLE_PRIVACY: z
      .enum(['true', 'false'])
      .default(['mock', 'test'].includes(import.meta.env.MODE) ? 'true' : 'false'),
    VITE_ENABLE_OPERATOR: z
      .enum(['true', 'false'])
      .default(['mock', 'test'].includes(import.meta.env.MODE) ? 'true' : 'false'),
    VITE_ENABLE_PERSONAL_CRITERIA: z
      .enum(['true', 'false'])
      .default(['mock', 'test'].includes(import.meta.env.MODE) ? 'true' : 'false'),
    VITE_ENABLE_REVIEWS: z
      .enum(['true', 'false'])
      .default(['mock', 'test'].includes(import.meta.env.MODE) ? 'true' : 'false'),
    VITE_ENABLE_ACTION_WRITES: z
      .enum(['true', 'false'])
      .default(['mock', 'test', 'production'].includes(import.meta.env.MODE) ? 'true' : 'false'),
    VITE_ENABLE_PLANNING: z
      .enum(['true', 'false'])
      .default(['mock', 'test', 'production'].includes(import.meta.env.MODE) ? 'true' : 'false'),
    VITE_ENABLE_ASSESSMENTS: z
      .enum(['true', 'false'])
      .default(['mock', 'test', 'production'].includes(import.meta.env.MODE) ? 'true' : 'false'),
    VITE_ENABLE_MAPPING: z
      .enum(['true', 'false'])
      .default(['mock', 'test'].includes(import.meta.env.MODE) ? 'true' : 'false'),
    VITE_APP_NAME: z.string().min(1).default('Eterate'),
  },
  runtimeEnv: {
    VITE_ENABLE_REMINDERS: import.meta.env.VITE_ENABLE_REMINDERS,
    VITE_ENABLE_PRIVACY: import.meta.env.VITE_ENABLE_PRIVACY,
    VITE_ENABLE_OPERATOR: import.meta.env.VITE_ENABLE_OPERATOR,
    VITE_ENABLE_PERSONAL_CRITERIA: import.meta.env.VITE_ENABLE_PERSONAL_CRITERIA,
    VITE_ENABLE_REVIEWS: import.meta.env.VITE_ENABLE_REVIEWS,
    VITE_ENABLE_ACTION_WRITES: import.meta.env.VITE_ENABLE_ACTION_WRITES,
    VITE_ENABLE_PLANNING: import.meta.env.VITE_ENABLE_PLANNING,
    VITE_ENABLE_ASSESSMENTS: import.meta.env.VITE_ENABLE_ASSESSMENTS,
    VITE_ENABLE_MAPPING: import.meta.env.VITE_ENABLE_MAPPING,
    VITE_APP_NAME: import.meta.env.VITE_APP_NAME,
  },
})
