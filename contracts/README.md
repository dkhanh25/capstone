# API contracts

**Khánh: đọc [PENDING.md](PENDING.md) trước.** File đó liệt kê các API chưa viết, lý do, chỗ UI khác docs và những điểm cần nhắc Nam chốt.

Each folder has an `openapi.yaml`, a shared `fixture.json` and a `README.md`. 35 of the 52 planned operations have a contract. How to write one: [contract guide](../docs/backend/contract-first.md).

| Folder | Operations | Match between UI and docs | State |
| --- | --- | --- | --- |
| [assessment](assessment/README.md) | Create and read an assessment run (2) | — | 1.0.0 |
| [uc03-dispute](uc03-dispute/README.md) | Dispute an assessment (1) | — | 1.0.0 |
| [uc04](uc04/README.md) | Gaps, priority, save a plan step (3) | — | 1.0.0 |
| [uc01-goals](uc01-goals/README.md) | Goals (5) | 85–90% | Proposed |
| [uc02-evidence](uc02-evidence/README.md) | Evidence and reported opinions (4) | 80–90% | Proposed |
| [uc03-cancel](uc03-cancel/README.md) | Cancel a run (1) | 90% | Proposed |
| [uc05-actions](uc05-actions/README.md) | Read, edit and progress steps (3) | 75–80% | Proposed |
| [uc07-catalog](uc07-catalog/README.md) | Published list (1), operator steps (6) | 80–90% | Proposed |
| [uc08a-reminders](uc08a-reminders/README.md) | Reminder and deliveries (3) | 85% | Proposed |
| [uc09-exports](uc09-exports/README.md) | Export (3) | 75–85% | Proposed |
| [uc11-personal-criteria](uc11-personal-criteria/README.md) | Private criteria (3) | 80–90% | Proposed |

The percentages are a judgment made on 2026-12-22 by comparing the desktop Figma text with FR, RP10, state tables and sequences. They are not measurements. Contracts were written from 75% up. Mobile frames and prototype links were not checked.

## Assumptions shared by the proposed contracts

1. A missing or malformed `If-Match` is `400 invalid_request`, like a missing `Idempotency-Key`. No earlier record decides this.
2. An `ETag` is opaque and changes with every change to the resource, including its state. Where no single-item GET exists, the body carries `etag`.
3. Lists accept `limit` from 1 to 100, default 20.
4. A `422` may carry `errors: [{pointer, detail}]`. The three 1.0.0 contracts do not declare this field.

Session transport is still open, so no file declares a security scheme.
