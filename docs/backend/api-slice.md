---
type: "Playbook"
title: "Implement an API slice"
description: "Workflow for implementing an endpoint against its contract, with idempotency, If-Match and a definition of done."
tags: ["backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-22T07:06:52+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D33", "resource": "/docs/decisions/d33.md", "title": "Approved data and API baseline"}, {"id": "RP10", "resource": "/report/research/rp10-data-api.md", "title": "Data and API design"}]
---

# Implement an API slice

One slice is one operation, or a few that are useless apart, delivered from migration to tests.

## Workflow

1. **Load only what applies**: the contract and fixture, FR acceptance conditions, use-case steps, ST table and [conventions](conventions.md). No contract yet: [write it first](contract-first.md).
2. **List the cases** before coding: success, each documented error, foreign owner, deleted basis, stale or concurrent write, replay. This list becomes the tests.
3. **Migration and entities** per [persistence](persistence.md).
4. **Service**, in the order below. Then the controller, mapper and DTOs.
5. **Tests** per [testing](testing.md), including the fixture bodies.
6. **Record** the implementing class and test next to the AC in the traceability view, or state that it still needs syncing.

If `backend/` does not exist yet, scaffold it from [conventions](conventions.md) first, as its own reviewable change: build file, shared error/web/persistence pieces, `V1` migration, an architecture test and one health check.

## Order of checks for a write

```text
session → headers and body shape → load target by (id, owner) → claim idempotency receipt
        → [replay: recheck access, return the stored body] → state / currentness / expected pointer
        → write → store receipt body → commit
```

The order is part of the contract. A replay must return the original `201` even when the basis has since changed, so the receipt comes before currentness checks. A deleted basis must return `404` instead of the receipt, so access comes before the receipt. Recheck access to references inside the stored body as well as to the path resource.

## Idempotency

One table, primary key `(actor_id, operation, idempotency_key)`, written in the caller's transaction. Wrap the write of a create operation in `IdempotencyService`:

```java
var request = new IdempotentRequest(ownerId, "createGoal", idempotencyKey, normalizedBody);
return idempotency.execute(request, GoalResponse.class, () -> saveGoal(ownerId, normalizedBody));
```

`T` in its signature is the response type of the operation, here `GoalResponse`. The first request runs the action and stores its response. A repeat returns the stored response without running it.

- `INSERT … ON CONFLICT DO NOTHING` makes a concurrent duplicate wait and then replay. Checking first and inserting later races, and catching the unique violation leaves the transaction aborted.
- The hash covers the path resource and the normalized body: trimmed text, and ID lists sorted because the contract treats them as sets.
- A rejected write rolls back its receipt, so the same key can succeed later.
- The stored body may hold private text. Deletion must redact it.
- Replays get a new correlation ID.

## If-Match

The tag is the head ID plus its `@Version`, so it also changes with the state. Lock the head row, compare the tag, then append the revision and move the pointer; `GoalServiceImpl` is the model to copy. The second of two matching requests waits for the lock and gets `412`. A tag the server never issued is stale, not malformed.

For an expected pointer in the body, lock the row that holds the pointer, then compare, and answer `409`. Plan and priority pointers live in `goal_workspace`, so moving them leaves the goal's tag alone; `PlanServiceImpl` is the model to copy. An operation that needs both locks the action before the workspace, as in `ActionServiceImpl`.

## Definition of done

- [ ] Status, headers and body validate against the OpenAPI file for success and every documented error.
- [ ] Foreign, unknown and deleted IDs give identical `404` bodies apart from the correlation ID.
- [ ] Each AC touched has a test naming it.
- [ ] Two concurrent writers and a double submit are tested when the operation moves a pointer or takes a key.
- [ ] Dependent results stop being current in the same transaction.
- [ ] No private text in logs, exception messages or problem details.
- [ ] `./mvnw verify` passes, including `ArchitectureTests`; report the actual output.
- [ ] Contract, domain map or requirement updated when behavior differed from them.
