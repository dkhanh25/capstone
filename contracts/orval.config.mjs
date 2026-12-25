import { readdirSync, existsSync } from 'node:fs'
import { defineConfig } from 'orval'

const slices = readdirSync('.').filter(name => existsSync(name + '/openapi.yaml'))
export default defineConfig(Object.fromEntries(slices.map(name => [name, {
  input: { target: './' + name + '/openapi.yaml' },
  output: {
    target: './generated/' + name + '.ts',
    mode: 'single',
    client: 'fetch',
    baseUrl: '/api/v1',
    headers: true,
    override: { fetch: { includeHttpResponseReturnType: true } }
  }
}])))
