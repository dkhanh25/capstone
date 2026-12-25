import assert from 'node:assert/strict'
import { readFileSync, readdirSync, writeFileSync, existsSync } from 'node:fs'
import { parse } from 'yaml'

const read = path => readFileSync(path, 'utf8')
const names = readdirSync('.').filter(name => existsSync(name + '/openapi.yaml'))
const fixtures = []
const operations = new Map()
const routes = new Set()
const imports = []
const typeTests = []
const add = (operationId, request, response) => fixtures.push({ operationId, request, response })
for (const name of names) {
  const spec = parse(read(name + '/openapi.yaml'))
  const client = await import('./generated/' + name + '.ts')
  assert.equal(spec.openapi, '3.1.0')
  assert.equal(spec.servers[0].url, '/api/v1')
  assert.ok(read('generated/' + name + '.ts').includes('OpenAPI spec version: ' + spec.info.version))
  const resolve = p => p.$ref ? p.$ref.slice(2).split('/').reduce((a, k) => a[k], spec) : p
  for (const [path, methods] of Object.entries(spec.paths)) {
    for (const [verb, op] of Object.entries(methods)) {
      if (!op.operationId) continue
      const id = op.operationId
      assert.equal(typeof client[id], 'function', id)
      assert(!operations.has(id), id)
      assert(!routes.has(verb + path), path)
      routes.add(verb + path)
      const params = (op.parameters ?? []).map(resolve)
      const auth = (op.security ?? spec.security).length > 0
      assert.equal(auth, !['registerAccount', 'requestEmailVerification', 'confirmEmailVerification',
        'createSession', 'requestRecovery', 'confirmRecovery'].includes(id), id)
      operations.set(id, { path, verb, op, params, auth, call: client[id] })
      imports.push("import { " + id + " } from './" + name + "'")
    }
  }
  const f = JSON.parse(read(name + '/fixture.json'))
  for (const c of Object.values(f.scenarios ?? {})) {
    if (c.request && c.response) add(c.operationId ?? 'listGoalAssessments', c.request, c.response)
  }
  if (name === 'assessment') {
    add('createAssessmentRun', f.setup.post, f.setup.http.accepted)
    add('getAssessmentRun', f.setup.get, f.scenarios.partial.http.final)
  }
  if (name === 'uc03-dispute') add('recordAssessmentDispute', f.request, f.response)
  if (name === 'uc04') {
    for (const [id, c] of Object.entries({
      listAssessmentGaps: f.readGaps, selectAssessmentPriority: f.selectPriority, savePlanStepDraft: f.saveStep
    })) add(id, c.request, c.response)
  }
}

// Only synthetic fixtures are used. No request can reach a live API.
const covered = new Set()
const previous = globalThis.fetch
let count = 0
try {
  for (const { operationId: id, request: req, response: res } of fixtures) {
    if (res.status >= 300) {
      typeTests.push('void (' + JSON.stringify(res.body) + ' satisfies Extract<Awaited<ReturnType<typeof ' +
        id + '>>, {status:' + res.status + '}>["data"])')
      continue
    }
    const { path, verb, op, params, auth, call } = operations.get(id)
    const expected = new URL(req.path, 'https://fixture.test')
    const match = expected.pathname.match(new RegExp('^/api/v1' + path.replaceAll('{id}', '([^/]+)') + '$'))
    assert(match, id + ' ' + req.path)
    const args = match.slice(1)
    if (op.requestBody) args.push(req.body)
    const query = params.filter(p => p.in === 'query')
    if (query.length) {
      const q = Object.fromEntries(expected.searchParams)
      for (const p of query) if (p.name in q && p.schema.type === 'integer') q[p.name] = Number(q[p.name])
      args.push(q)
    }
    const hdrs = params.filter(p => p.in === 'header')
    if (hdrs.length) args.push(Object.fromEntries(hdrs.map(p => [p.name, req.headers[p.name]])))
    const token = auth ? req.headers?.Authorization ?? 'Bearer fixture-access' : null
    args.push(token ? { headers: { Authorization: token } } : {})
    let invoked = false
    globalThis.fetch = async (url, init) => {
      invoked = true
      const actual = new URL(url, expected.origin)
      assert.equal(actual.origin + actual.pathname, expected.origin + expected.pathname, id)
      assert.deepEqual([...actual.searchParams].sort(), [...expected.searchParams].sort(), id)
      assert.equal(init.method, verb.toUpperCase(), id)
      const h = new Headers(init.headers)
      assert.equal(h.get('Authorization'), token, id)
      for (const p of hdrs) assert.equal(h.get(p.name), req.headers[p.name], id)
      if (op.requestBody) assert.deepEqual(JSON.parse(init.body), req.body, id)
      return new Response(JSON.stringify(res.body), { status: res.status, headers: res.headers })
    }
    const result = await call(...args)
    assert(invoked, id)
    assert.equal(result.status, res.status, id)
    if (res.body) assert.deepEqual(result.data, res.body, id)
    assert.equal(result.headers.get('X-Correlation-ID'), res.headers['X-Correlation-ID'])
    typeTests.push('void ' + id + '(' + args.map(a => JSON.stringify(a)).join(', ') + ')')
    if (res.body) typeTests.push('void (' + JSON.stringify(res.body) + ' satisfies Extract<Awaited<ReturnType<typeof ' +
      id + '>>, {status:' + res.status + '}>["data"])')
    covered.add(id)
    count++
  }
} finally {
  globalThis.fetch = previous
}
assert.equal(operations.size, 57, 'Update the reviewed route inventory when the scope changes')
assert.deepEqual([...operations.keys()].filter(id => !covered.has(id)), [])
// Compile only. This file is never imported or executed.
writeFileSync('generated/fixture-types.ts', imports.join('\n') + '\nfunction compileOnly() {\n' + typeTests.join('\n') + '\n}\n')
console.log(count + ' successful mock calls across ' + covered.size + ' operations')
