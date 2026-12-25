import { fileURLToPath } from 'node:url'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'
export default defineConfig({
  plugins: [react()],
  resolve: { alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) } },
  test: {
    environment: 'jsdom',
    setupFiles: ['./src/test/setup.ts'],
    include: ['src/**/*.test.{ts,tsx}', 'mocks/**/*.test.ts'],
    coverage: {
      provider: 'v8',
      exclude: [
        'src/api/generated/**',
        'src/routeTree.gen.ts',
        '**/*.stories.tsx',
        'src/components/ui/**',
      ],
    },
  },
})
