import { defineConfig } from '@playwright/test'

const baseURL = 'http://127.0.0.1:4173'
const target = 'http://127.0.0.1:4100'
export default defineConfig({
  testDir: './e2e',
  workers: 1,
  timeout: 45000,
  use: { baseURL, trace: 'retain-on-failure' },
  projects: process.env.CI
    ? [{ name: 'chromium' }]
    : [
        { name: 'chrome', use: { channel: 'chrome' } },
        { name: 'edge', use: { channel: 'msedge' } },
      ],
  webServer: [
    { command: 'tsx mocks/server/index.ts', url: `${target}/__mock`, env: { MOCK_PORT: '4100' } },
    {
      command: 'tsx scripts/preview.ts',
      url: `${baseURL}/_shell.html`,
      env: { API_TARGET: target },
    },
  ],
})
