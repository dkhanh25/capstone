---
type: "Playbook"
title: "Write an API contract"
description: "Author an OpenAPI 3.1 contract and shared fixture for an operation before implementing it."
tags: ["backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-22T07:06:52+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D33", "resource": "/docs/decisions/d33.md", "title": "Approved data and API baseline"}, {"id": "RP10", "resource": "/report/research/rp10-data-api.md", "title": "Data and API design"}]
---

# Write an API contract

The frontend generates its client from OpenAPI, so the contract is agreed before code. Do not generate it from controllers. Use the existing [assessment](../../contracts/assessment/README.md), [UC04](../../contracts/uc04/README.md) and [dispute](../../contracts/uc03-dispute/README.md) folders as the pattern.

## Steps

1. **Collect the obligations.** RP10 §3 row for the route, the use-case steps including A and E branches in [RP07](../../report/research/rp07-use-cases.md), the FR acceptance conditions, the matching ST table and the component sequence. Check [the gap list](domain-map.md#specification-gaps-found-while-mapping).
2. **Settle open choices.** If a choice changes behavior and no record decides it, list the options with a recommendation and ask. Record a real decision under `docs/decisions/`; otherwise mark it as an assumption in the contract README.
3. **Write `contracts/<use-case>/openapi.yaml`** covering one use-case slice, not the whole API.
4. **Write `fixture.json`**: one base scenario continuing the shared story (`g1`, `gr3`, `er8`, `cv1`, `as1`, `plan-r4`) and an entry per alternative: stale, conflict, replay, foreign owner, deleted basis, invalid body, temporary failure. State expected effects, including what must **not** change.
5. **Write `README.md`**: identity and write boundaries, error-to-UI behavior, retry behavior.
6. **Validate** that every fixture body matches its schema with the helper in [testing](testing.md#contract-checks).
7. Link the folder from RP10 and the domain map, and tell the frontend owner what changed.

## Schema rules

- `openapi: 3.1.0`, server `/api/v1`, stable `operationId`; examples use synthetic data only.
- Closed objects: `additionalProperties: false` with a full `required` list. A field that may be empty is required and nullable.
- IDs are opaque strings matching `^[A-Za-z0-9_-]+$`. The server uses UUIDs; clients must not rely on that.
- Name revisions explicitly (`goalRevisionId`), never a bare `version`.
- Lists return `{items, nextCursor}`.
- Every operation documents `401`, `404` where a resource is addressed, `500` and `503`, plus `400`, `415` and `422` when it takes a body. Every response declares `X-Correlation-ID` and `Cache-Control: no-store`.
- `Problem.code` is an enum of exactly the codes that file can return.

## Which concurrency control

| Operation | Use |
| --- | --- |
| Update of one existing resource | `ETag` and `If-Match`; stale is `412 stale_revision` |
| Creation that moves a "current" pointer | Expected pointer in the body, null for none; mismatch is `409 <thing>_changed` |
| Creation with lasting effect or cost | `Idempotency-Key`, scoped to owner and operation; different body is `409 idempotency_conflict` |
| Long work | `202`, `Location` and a status resource; failure appears in its `state` and `reason`, with HTTP `200` |

Changing a published contract is a joint decision. Prefer additions; closed schemas mean even a new response field needs the client regenerated.
