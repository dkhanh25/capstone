# Eterate frontend

Run commands from this directory with Node 26.15.1 LTS and pnpm 12.30.1. The repository must include the adjacent [OpenAPI contracts](../contracts/README.md).

```sh
pnpm install --frozen-lockfile
pnpm dev:mock
```

Open [Goals](http://127.0.0.1:5173/goals) and [Mock controls](http://127.0.0.1:4000/__mock). Installation generates the client and route tree. Husky registers staged checks before commit and full frontend lint before push unless another hook path is configured. See [local checks, Spring browser test and API coverage](integration-notes.md). The lockfile pins application packages. TanStack's optional package skill prompts can be skipped. See [project playbooks](../docs/frontend/index.md).

## Development

| Command                                                | Purpose                                                                                                                            |
| ------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------------------- |
| `pnpm dev`                                             | Vite on port 5173. Proxy /api/v1 to API_TARGET, default http://127.0.0.1:8080                                                      |
| `pnpm dev:mock`                                        | Start Vite with the local mock API on port 4000                                                                                    |
| `pnpm mock`, `pnpm mock:reset`                         | Start the standalone server or reset its state                                                                                     |
| `pnpm api:lint`, `pnpm api:generate`, `pnpm api:watch` | Validate specs, regenerate Orval code, or watch contracts                                                                          |
| `pnpm generate`                                        | Refresh both generated clients and route tree                                                                                      |
| `pnpm storybook`, `pnpm build-storybook`               | Open port 6006 or build static stories                                                                                             |
| `pnpm lint`, `pnpm format`, `pnpm typecheck`           | Biome checks, safe fixes and strict TypeScript                                                                                     |
| `pnpm test`, `pnpm test:run`, `pnpm test:coverage`     | Vitest watch, one pass or V8 coverage                                                                                              |
| `pnpm check`                                           | Generation, lint, types and unit tests                                                                                             |
| `pnpm build`, `pnpm preview`                           | Build the static SPA or serve it on port 4173                                                                                      |
| `pnpm test:e2e`                                        | Test the existing production build in installed Chrome and Edge on 4173 with a dedicated mock on 4100. CI uses Playwright Chromium |

### Mock scenarios

The HTTP server, Storybook and tests reuse [MSW handlers](mocks/handlers/index.ts). The server uses MSW 3 getResponse and Node HTTP. No mock interception is installed in the product app. Use synthetic inputs only. The mock server deliberately allows a demo owner without credentials. It cannot establish authorization or backend correctness.

- Pick normal, empty or large data. Changing datasets reseeds data. Refresh the app after changing session or dataset. Writes survive page reloads until reset or server restart.
- Inject one HTTP failure, disconnect a request, or delay responses. Transient failures may be followed by a successful Query retry. To test UI retry select 500 after loading the page, then change a filter.
- Run a sample assessment for g1 and watch the live, bounded request log. Select the outcome before admission. A historical result remains a successful run. The timeout fixture accelerates time. The dashboard polls the same run until terminal.
- Goal list, detail, create, patch, transition, published catalog, private criterion version reads, account access, and assessment submission and polling are covered. Unhandled API routes return 501. The simulated lifecycle is intentionally narrower than full backend validation. Unknown operations never go to Spring.
- In the goal editor, try the two published versions of SWE-TST-02. Goal g5 retains a retired version. Open g3 to see a private pin, then create a goal on the same page to reuse it, or look up pc1 in the personal picker. [UC11](../contracts/uc11-personal-criteria/README.md) only lists versions by known ID. A full private library still needs [D14.05](../contracts/PENDING.md).
- For scripts, POST JSON to /__mock/config with X-Mock-Control set to 1. Read /__mock/state, stream /__mock/events or POST /__mock/reset and /__mock/clear with the same control header. Controls bind to loopback only. See [settings](mocks/db/create-db.ts).

Example from PowerShell:

```powershell
$api = 'http://127.0.0.1:4000/api/v1'
$body = @{title='Review a pull request';skillContext='API';minutesPerSession=20;criteria=@()} | ConvertTo-Json
Invoke-RestMethod "$api/goals" -Method Post -Headers @{'Idempotency-Key'='demo-create-01'} -ContentType application/json -Body $body
Invoke-RestMethod "$api/goals"
```

### Implementation boundaries

Follow [D36](../docs/decisions/d36.md) for same-origin bearer transport and [UC00](../docs/frontend/uc00-access.md) for access states. Private pages redirect signed-out users to /login. Registration, verification resend and recovery start there. Email links open /verify-email or /reset-password and supply a one-time fragment. Never put credentials in VITE_ variables, logs, query strings or Query keys. D36 accepts script exposure of the stored token. Use HTTPS and a restrictive deployment CSP.

In mock mode open /login directly or select the expired session on the dashboard. Use only the [synthetic login fixture](../contracts/uc00-accounts/fixture.json). The mock accepts the existing learner, returns neutral registration and recovery receipts and sends no mail. Use /verify-email#id=ev1&token=fixture-verify and /reset-password#id=rec1&token=fixture-reset locally. After reset use the fixture's reset password. Each confirmation works once per mock reset. Playwright seeds the owner for workspace suites and starts the access suite with empty browser storage.

The frontend generates Axios and React Query code independently of the contract-side Fetch verification client. Check spec maturity in each OpenAPI info.version and README. Run generation after branch switches. Never edit generated files. The existing goals route demonstrates typed search, query options and component imports. Each new feature should supply a shared mock scenario and regression test.

Deploy only dist/client. Serve existing assets as files and route /api/v1 to Spring before rewriting HTML navigation requests to /_shell.html. Do not deploy Storybook, mocks or a Node SSR service. See [the preview server](scripts/preview.ts) for the fallback behavior.

Open /evidence?goalId=g1 in mock mode to inspect evidence revisions, filter sources, and exercise create, edit and conflict recovery (UC02 and UC10).

### Mapping review (UC03)

Run `pnpm dev:mock` and open `/evidence?goalId=g1`. Select the latest seeded evidence revision and the shared criterion, then start mapping. The fixture proposes two independent links for er8 and cv1. Other inputs may yield an empty result. Use the mock dashboard before submission to exercise historical, pending, insufficient, canceled, timeout and invalidOutput outcomes. The run selection lives in the page and is cleared on reload.

Mapping defaults to enabled in mock and test modes. Set `VITE_ENABLE_MAPPING=true` at build time only for an API that implements mapping admission, status, cancellation, proposals and decisions. Playwright exercises this opt-in on port 4180 against the isolated test API on 4100, alongside the normal production preview on 4173.

### Assessment (UC03)

Use the same evidence workspace to select inputs and run an assessment directly or after reviewing a mapping. A successful result is matched by assessment ID across history pages. Mock UC02 supplies only the first segment of er8, so the mock omits the longer UC03 example's second citation. Other inputs without matching fixture evidence show insufficient evidence. Pending runs are tracked in the mounted workspace. Completed results can be reopened from history.

Direct assessment defaults to enabled in production, mock and test builds. Use `VITE_ENABLE_ASSESSMENTS=false` if the server lacks admission, polling, cancellation, history or dispute handling. Mapping has a separate flag.

### Gaps and plan handoff (UC04)

In mock mode, request an assessment of g1 with er8 and cv1. Select an unresolved condition, edit its reason and save the priority. Discarding the next draft keeps this selection. Saving appends a step. You can also add a manual step without an assessment. The mock starts g1 with the UC05 plan fixture. Open drafts live only in the current view.

Planning defaults to enabled in production, mock and test builds. Use `VITE_ENABLE_PLANNING=false` if the API lacks gap reads, priority selection, plan revision writes or action listing.

### Action workspace (UC05)

Open /plan?goalId=g1 from the goal details. Plan reads and manual append use the M1 API. The linked assessment handoff continues to use UC04. Set VITE_ENABLE_ACTION_WRITES=true only where action PATCH, transitions and result recording exist. Mock and test modes enable them by default. A saved result remains pinned to the step revision, and completion can reuse it without submitting another result.

### Reviews and history (UC06)

Open /history?goalId=g1 from the plan in mock mode. Record a review of a goal or a step, optionally linking its latest result and a current evidence revision. The choice of next step is recorded without executing it. History and resume recheck access, and display unavailable entries without their private content. A review draft returned by the server pre-fills the reflection. There is no draft-write operation in this contract. Enable VITE_ENABLE_REVIEWS=true only on APIs providing reviews, history and resume.

### Learner criteria (UC07 and UC11)

Open /criteria?goalId=g1 from goal details. Search published versions by title, code or domain. Confirm an exact version and its role before updating the goal. In mock mode, open /criteria?goalId=g3&tab=personal&personalId=pc1 to inspect a private example. Keep the ID returned after creation. UC11 currently offers a version list by ID only. Publishing a new personal version never moves a goal automatically.

VITE_ENABLE_PERSONAL_CRITERIA=true enables private reads and writes for an API implementing UC11. The default is off outside mock and test modes. The published catalog uses the existing shared read API. Operator publishing and retirement are separate from this learner view.

### Flow coverage and build switches

Production builds enable direct assessments and priority-based planning by default. Set `VITE_ENABLE_ASSESSMENTS=false` and `VITE_ENABLE_PLANNING=false` to disable both at build time. The backend model is simulated. The direct path submits an empty mapping decision list. The separate mapping review needs its own API and switch.

The following screens use the generated clients and the local mock in development. The three switches default to off outside mock and test modes. Leave each off until its server operations are deployed.

| Flow            | Entry in mock mode                                                                 | Behavior and limits                                                                                                                                                                                                                                                                         |
| --------------- | ---------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| UC07 catalog    | Select operator in the mock dashboard, reload, open Account → Quản trị bộ tiêu chí | Create or copy a draft, edit, review, publish and retire the returned version. Editing invalidates approval. The API does not list drafts or return a version ETag for older published entries. Finish the sequence before leaving. Uses `VITE_ENABLE_OPERATOR`.                            |
| UC08a reminders | Plan → Lịch rà soát or `/schedule?goalId=g1`                                       | One schedule per goal. Confirm email separately. Today shows eligible checkpoints. The mock simulates handover and never sends mail. Uses `VITE_ENABLE_REMINDERS`.                                                                                                                          |
| UC09 data       | Account → Dữ liệu cá nhân or `/privacy?goalId=g1`                                  | Request an account or goal JSON export. Preview deletion before confirming. Evidence and personal criteria have their own entry points. The mock only exports the contract envelope. The status receipt for account deletion stays in memory in the active tab. Uses `VITE_ENABLE_PRIVACY`. |
| UC05 feedback   | Open the sample suggestion at `/plan?goalId=g1`                                    | Rate, revise or withdraw. The example is restricted to mock and browser test modes. A live suggestion read with the latest feedback pointer is pending.                                                                                                                                     |

The [browser scenarios](e2e/extended.spec.ts) also cover accent-insensitive goal search across pages and assessment comparisons. For the remaining data dependencies see [pending operations](../contracts/PENDING.md). The default Playwright suite exercises simulated accounts and data. The [local Spring browser test](integration-notes.md) uses a disposable account and PostgreSQL.
