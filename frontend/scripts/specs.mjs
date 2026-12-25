import { existsSync, readdirSync } from 'node:fs'
export const specs = () =>
  readdirSync('../contracts')
    .map((name) => [name, `../contracts/${name}/openapi.yaml`])
    .filter(([, path]) => existsSync(path))
