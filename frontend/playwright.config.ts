import { defineConfig } from '@playwright/test'

const baseURL = 'http://127.0.0.1:4173'
const target = 'http://127.0.0.1:4100'
export default defineConfig({
  testDir: './e2e',
  workers: 1,
  timeout: 45000,
  use: {
    baseURL,
    trace: 'retain-on-failure',
    storageState: {
      cookies: [],
      origins: [baseURL, 'http://127.0.0.1:4180'].map((origin) => ({
        origin,
        localStorage: [{ name: 'eterate.access', value: 'fixture-access' }],
      })),
    },
  },
  projects: process.env.CI
    ? [{ name: 'chromium' }]
    : [
        { name: 'chrome', use: { channel: 'chrome' } },
        { name: 'edge', use: { channel: 'msedge' } },
      ],
  webServer: [
    {
      command: 'vite --port 4180 --mode mapping-test',
      url: 'http://127.0.0.1:4180/',
      env: {
        API_TARGET: target,
        VITE_ENABLE_MAPPING: 'true',
        VITE_ENABLE_PERSONAL_CRITERIA: 'true',
        VITE_ENABLE_ACTION_WRITES: 'true',
        VITE_ENABLE_REVIEWS: 'true',
        VITE_ENABLE_REMINDERS: 'true',
        VITE_ENABLE_PRIVACY: 'true',
        VITE_ENABLE_OPERATOR: 'true',
        VITE_ENABLE_ASSESSMENTS: 'true',
        VITE_ENABLE_PLANNING: 'true',
      },
    },
    { command: 'tsx mocks/server/index.ts', url: `${target}/__mock`, env: { MOCK_PORT: '4100' } },
    {
      command: 'tsx scripts/preview.ts',
      url: `${baseURL}/_shell.html`,
      env: { API_TARGET: target },
    },
  ],
})
