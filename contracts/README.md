# API contracts

All **69 operations** have OpenAPI 3.1.0 contracts and fixtures in 18 folders. The HTTP base path remains `/api/v1`. Each file’s `info.version` identifies its own contract revision. Directions are approved. Schemas can still change while they are implemented. [Open issues and UI needs outside the inventory](PENDING.md) · [Authoring guide](../docs/backend/contract-first.md).

## Verify the generated Fetch client

The [frontend application](../frontend/README.md) uses its own Axios and TanStack Query generator. Run `pnpm api:generate` in `frontend/` after contract changes.

For the independent Fetch checks, start at the repository root with Node 22.19+ and npm.

```sh
cd contracts
npm ci
npm run check
```

Use `npm run generate` for generation alone. [Orval configuration](orval.config.mjs) discovers each immediate subfolder containing openapi.yaml. Orval 8.55.0 writes one Fetch module per slice into ignored `contracts/generated/`. Import by module to keep duplicate schema names such as Problem isolated. Edit the YAML and fixtures together. Never edit the generated modules. The fixture-types file is compile-only. Each generated file includes its exact spec version.

```ts
import { recordActionResult } from './generated/uc05-progress'

export async function saveProgress(id: string, note: string, etag: string, key: string, token: string) {
  const response = await recordActionResult(
    id, { note }, { 'If-Match': etag, 'Idempotency-Key': key },
    { headers: { Authorization: 'Bearer ' + token } }
  )
  if (response.status === 201) return { result: response.data, etag: response.headers.get('ETag') }
  throw new Error(response.data.code)
}
```

Pass a bearer explicitly in the final RequestInit for protected routes. Use the receipt only for account deletion status. Public login and registration need no bearer. Generated Fetch calls return status, data and headers. Branch on status before reading data and ignore data on 204. Server-side checks remain necessary for lengths, authorization, dates, span validity and state-dependent rules.

`npm run check` regenerates clients, checks operation IDs and versions, calls every operation through mocked Fetch, and compiles successful fixture inputs and response types including error examples plus [negative type tests](client-types.ts) with strict TypeScript. No backend is contacted.

## Contract inventory

| Folder | Operations | Match between UI and docs | State |
| --- | --- | --- | --- |
| [uc00-accounts](uc00-accounts/README.md) | Registration, verification, sessions, recovery, display name (9) | — | D36 |
| [uc03-mapping](uc03-mapping/README.md) | Read proposals and record decisions (2) | — | D37 |
| [assessment](assessment/README.md) | Create and read assessment, mapping or plan runs (2) | — | 2.1.0 |
| [uc03-assessments](uc03-assessments/README.md) | Read assessment history (1) | — | D39 |
| [uc03-dispute](uc03-dispute/README.md) | Dispute an assessment (1) | — | 2.0.0-rc.2 |
| [uc04](uc04/README.md) | Gaps, priority and its order, save a plan step (5) | — | 2.2.0 |
| [uc01-goals](uc01-goals/README.md) | Goals (5) | 85–90% | D39 |
| [uc02-evidence](uc02-evidence/README.md) | Evidence and reported opinions (4) | 80–90% | D39 |
| [uc03-cancel](uc03-cancel/README.md) | Cancel a run (1) | 90% | D39 |
| [uc05-actions](uc05-actions/README.md) | Read, edit, split, reorder and progress steps (5) | 75–80% | 0.4.0 |
| [uc05-progress](uc05-progress/README.md) | Manual action, result, suggested steps, versioned feedback (4) | — | 0.2.0 |
| [uc06-reviews](uc06-reviews/README.md) | Review, history, drafts, resume (6) | — | 0.3.0 |
| [uc07-catalog](uc07-catalog/README.md) | Published list (1), operator steps (6), drafts and history (2) | 80–90% | 0.3.0 |
| [uc08a-reminders](uc08a-reminders/README.md) | Reminder and deliveries (3) | 85% | D39 |
| [uc08a-checkpoints](uc08a-checkpoints/README.md) | Goal checkpoints (1) | — | D38 |
| [uc09-exports](uc09-exports/README.md) | Export (3) | 75–85% | D39 |
| [uc09-deletions](uc09-deletions/README.md) | Preview, confirm and track deletion (3) | — | D38 |
| [uc11-personal-criteria](uc11-personal-criteria/README.md) | Private criteria: create, revise, list, archive (5) | 80–90% | 0.3.0 |

The percentages are a judgment made on 2026-12-22 by comparing the desktop Figma text with FR, RP10, state tables and sequences. They are not measurements. The 75% cutoff applied to the December 22 batch. Mobile frames and prototype links were not checked.

## Assumptions shared by the proposed contracts

1. A missing or malformed `If-Match` is `400 invalid_request`, like a missing `Idempotency-Key`. Accepted in D39.
2. An `ETag` is opaque and changes with every change to the resource, including its state. Where no single-item GET exists, the body carries `etag`.
3. Lists accept `limit` from 1 to 100, default 20.
4. A `422` may carry `errors: [{pointer, detail}]`.

## Approved directions

Khánh and Nam approved [D36](../docs/decisions/d36.md), [D37](../docs/decisions/d37.md) and [D38](../docs/decisions/d38.md). [D39](../docs/decisions/d39.md) lists what Nam changed on 25 December: gap currentness, the `unmet` finding, field errors, link limits, history events, checkpoint visibility and `inUse`. Regenerate the client after pulling. The uploaded report is frozen. Contract approval alone does not establish backend implementation.

## Request and retry rules

Use an opaque Idempotency-Key on each new write intent where declared. Authenticate, verify ownership and check deletion markers before replay. An identical accepted request replays its existing receipt without another write. Reuse with changed input returns 409 idempotency_conflict. For a fresh write check the expected pointer or If-Match in the same transaction. Missing or malformed required headers return 400. A stale tag returns 412. Reload on conflicts and use a new key after editing. Keep unsaved input on errors.

Use the same public 404 for unknown, foreign or deleted owner resources. Handle 401 by clearing invalid access. A status receipt cannot reauthenticate an owner. Correct 400/415/422 inputs before retrying. On ambiguous network or 500/503 failures retry unchanged intents with backoff while authorized. See the special [account deletion recovery procedure](uc09-deletions/README.md). Read operations never write business data.
