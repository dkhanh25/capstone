# API contracts

All **56 planned operations** have OpenAPI 3.1.0 contracts and fixtures in 18 folders. The HTTP base path remains `/api/v1`. Each file’s `info.version` identifies its own contract revision. Drafts still require joint review. [Open issues and UI needs outside the inventory](PENDING.md) · [Authoring guide](../docs/backend/contract-first.md).

## Contract inventory

| Folder | Operations | Match between UI and docs | State |
| --- | --- | --- | --- |
| [uc00-accounts](uc00-accounts/README.md) | Registration, verification, sessions, recovery (8) | — | DEC-1 review |
| [uc03-mapping](uc03-mapping/README.md) | Read proposals and record decisions (2) | — | DEC-2 review |
| [assessment](assessment/README.md) | Create and read assessment or mapping runs (2) | — | 2.0.0-rc.1 |
| [uc03-assessments](uc03-assessments/README.md) | Read assessment history (1) | — | Draft for DEC-3 joint review |
| [uc03-dispute](uc03-dispute/README.md) | Dispute an assessment (1) | — | 2.0.0-rc.1 |
| [uc04](uc04/README.md) | Gaps, priority, save a plan step (3) | — | 2.0.0-rc.1 |
| [uc01-goals](uc01-goals/README.md) | Goals (5) | 85–90% | Proposed |
| [uc02-evidence](uc02-evidence/README.md) | Evidence and reported opinions (4) | 80–90% | Proposed |
| [uc03-cancel](uc03-cancel/README.md) | Cancel a run (1) | 90% | Proposed |
| [uc05-actions](uc05-actions/README.md) | Read, edit and progress steps (3) | 75–80% | Proposed |
| [uc05-progress](uc05-progress/README.md) | Manual action, result, versioned feedback (3) | — | D38 review |
| [uc06-reviews](uc06-reviews/README.md) | Review, history, resume (3) | — | D38 review |
| [uc07-catalog](uc07-catalog/README.md) | Published list (1), operator steps (6) | 80–90% | Proposed |
| [uc08a-reminders](uc08a-reminders/README.md) | Reminder and deliveries (3) | 85% | Proposed |
| [uc08a-checkpoints](uc08a-checkpoints/README.md) | Goal checkpoints (1) | — | D38 review |
| [uc09-exports](uc09-exports/README.md) | Export (3) | 75–85% | Proposed |
| [uc09-deletions](uc09-deletions/README.md) | Preview, confirm and track deletion (3) | — | D38 review |
| [uc11-personal-criteria](uc11-personal-criteria/README.md) | Private criteria (3) | 80–90% | Proposed |

The percentages are a judgment made on 2026-12-22 by comparing the desktop Figma text with FR, RP10, state tables and sequences. They are not measurements. The 75% cutoff applied to the December 22 batch. Mobile frames and prototype links were not checked.

## Assumptions shared by the proposed contracts

1. A missing or malformed `If-Match` is `400 invalid_request`, like a missing `Idempotency-Key`. No earlier record decides this.
2. An `ETag` is opaque and changes with every change to the resource, including its state. Where no single-item GET exists, the body carries `etag`.
3. Lists accept `limit` from 1 to 100, default 20.
4. A `422` may carry `errors: [{pointer, detail}]`. The three contracts derived from 1.0.0 do not declare this field.

## Nam review · 24 December

Khánh approved both directions. The implementation and joint sign-off remain open. The uploaded report is frozen.

1. [DEC-1 / D36](../docs/decisions/d36.md) and [UC00](uc00-accounts/README.md). Review localStorage exposure, immediate revocation and verification. All protected routes use HTTP bearer. The catalog 403 code changes from `catalog_permission_required` to `forbidden`. Update client error handling.
2. [DEC-2 / D37](../docs/decisions/d37.md) and [mapping examples](uc03-mapping/fixture.json). Review condition-level decisions, the provisional selection rule and the status union across polling and cancellation. Keep the existing run operation IDs.
3. [D38](../docs/decisions/d38.md) covers DEC-7 and DEC-10–12. Review the ten new operations, receipt timing, feedback withdrawal and saved-result completion. DEC-6 still covers the original 29 proposed operations. Each OpenAPI file declares its contract version.

## Request and retry rules

Use an opaque Idempotency-Key on each new write intent where declared. Authenticate, verify ownership and check deletion markers before replay. An identical accepted request replays its existing receipt without another write. Reuse with changed input returns 409 idempotency_conflict. For a fresh write check the expected pointer or If-Match in the same transaction. Missing or malformed required headers return 400. A stale tag returns 412. Reload on conflicts and use a new key after editing. Keep unsaved input on errors.

Use the same public 404 for unknown, foreign or deleted owner resources. Handle 401 by clearing invalid access. A status receipt cannot reauthenticate an owner. Correct 400/415/422 inputs before retrying. On ambiguous network or 500/503 failures retry unchanged intents with backoff while authorized. See the special [account deletion recovery procedure](uc09-deletions/README.md). Read operations never write business data.
