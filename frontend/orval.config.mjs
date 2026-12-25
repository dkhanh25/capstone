import { defineConfig } from 'orval'
import { specs } from './scripts/specs.mjs'
export default defineConfig(
  Object.fromEntries(
    specs().map(([name, target]) => [
      name,
      {
        input: { target },
        output: {
          target: `./src/api/generated/${name}.ts`,
          mode: 'single',
          client: 'react-query',
          httpClient: 'axios',
          baseUrl: '/api/v1',
          headers: true,
          override: {
            mutator: { path: './src/api/http-client.ts', name: 'request' },
            query: { signal: true },
          },
        },
      },
    ]),
  ),
)
