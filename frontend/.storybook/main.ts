import { copyFileSync, mkdirSync } from 'node:fs'
import { createRequire } from 'node:module'
import { fileURLToPath } from 'node:url'
import type { StorybookConfig } from '@storybook/react-vite'
import tailwind from '@tailwindcss/vite'

const resolve = createRequire(import.meta.url).resolve
mkdirSync('.storybook/static', { recursive: true })
copyFileSync(resolve('msw/mockServiceWorker.js'), '.storybook/static/mockServiceWorker.js')
export default {
  stories: ['../src/**/*.stories.tsx'],
  framework: {
    name: '@storybook/react-vite',
    options: { builder: { viteConfigPath: '.storybook/vite.config.ts' } },
  },
  addons: ['@storybook/addon-a11y'],
  staticDirs: ['./static'],
  core: { disableTelemetry: true },
  viteFinal: async (config) => {
    config.define = {
      ...config.define,
      'import.meta.env.VITE_ENABLE_PERSONAL_CRITERIA': JSON.stringify('true'),
    }
    config.resolve ??= {}
    config.resolve.alias = {
      ...config.resolve.alias,
      '@': fileURLToPath(new URL('../src', import.meta.url)),
    }
    config.plugins?.push(tailwind())
    return config
  },
} satisfies StorybookConfig
