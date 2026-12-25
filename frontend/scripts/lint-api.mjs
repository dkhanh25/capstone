import { spawnSync } from 'node:child_process'
import { readFileSync } from 'node:fs'
import { parse } from 'yaml'
import { specs } from './specs.mjs'

const ids = new Set()
const files = specs().map(([, path]) => path)
if (!files.length) throw Error('No OpenAPI inputs')
for (const file of files) {
  const doc = parse(readFileSync(file, 'utf8'))
  for (const path of Object.values(doc.paths))
    for (const [method, op] of Object.entries(path)) {
      if (!/^(post|get|put|patch|delete|head|options|trace)$/.test(method)) continue
      if (!op.operationId || ids.has(op.operationId))
        throw Error(`Missing or duplicate operationId in ${file}`)
      ids.add(op.operationId)
    }
}
console.log(files.length, 'specifications,', ids.size, 'operations')
const result = spawnSync(
  process.execPath,
  [
    'node_modules/@redocly/cli/bin/cli.js',
    'lint',
    '--skip-rule',
    'operation-4xx-response',
    ...files,
  ],
  { stdio: 'inherit' },
)
process.exitCode = result.status ?? 1
