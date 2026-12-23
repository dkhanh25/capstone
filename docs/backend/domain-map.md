---
type: "Domain Contract"
title: "Domain map for backend work"
description: "Backend orientation: product loop, modules, state machines, endpoint inventory and open specification gaps."
tags: ["backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-22T07:10:12+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "RP10", "resource": "/report/research/rp10-data-api.md", "title": "Data and API design"}, {"id": "RP13", "resource": "/report/research/rp13-rp16-handoff.md", "title": "Stack, test and deployment handoff"}, {"id": "BR", "resource": "/docs/domain/behavior-contracts.md", "title": "Approved business rules"}, {"id": "RP08", "resource": "/docs/domain/rp08-model-contracts.md", "title": "Lifecycle contracts"}]
---

# Domain map for backend work

A navigation aid. The linked records stay authoritative; when this page disagrees with them, they win and this page needs fixing.

## The product in one paragraph

Eterate helps students and working engineers develop Software Engineering skills through a repeatable cycle: goal and context → evidence → qualified interpretation → chosen next action → result → review → revised plan or pause. An external model proposes mappings, interpretations and next steps. The backend validates them, and the owner decides. The product certifies nothing: missing evidence means *unknown*, never *unable*, and completing an action or clicking a reminder never raises a skill.

## Actors

| Actor | Can | Cannot |
| --- | --- | --- |
| A01 Learner (owner) | Everything on their own records; read published catalog | See any other owner's data |
| A02 Catalog operator | Draft, review, publish, retire shared criteria | Open private records through the catalog role |
| A03 Inference service | Receive selected, permitted input; return proposals | Write data, grant access, publish |
| A04 Email delivery | Receive delivery fields and a return link | See evidence or assessment text |

One person may hold A01 and A02 with separate permissions. The scheduler is internal, not an actor.

## Rules that shape almost every endpoint

1. **Owner scope.** The owner comes from the session, never from the request. Someone else's ID, an unknown ID and deleted content all return the same `404 resource_not_found`.
2. **Immutable revisions.** Goals, evidence, criteria, actions and plans append revisions and move a current pointer. Inputs to an analysis are pinned by revision ID.
3. **Support and currentness are separate.** Support is `supported | partial | insufficient | conflicting`. Currentness is `current | stale | historical | redacted`. Never merge them into one status.
4. **Processing failure is not a result.** `failed/timed_out` differs from a succeeded run whose support is `insufficient`.
5. **Proposal, owner decision and assessment are three records.** A decision never edits the proposal. A dispute never edits the assessment.
6. **Currentness holds at acknowledgement.** Once an edit or delete is acknowledged, the next read cannot show the old result as current or the deleted text at all.
7. **AI outage leaves manual work usable.** Planning, reviewing and editing never depend on the model.

Sources: [BR01–BR16](../domain/behavior-contracts.md), [cross-cutting flow rules G01–G06](../domain/use-case-contracts.md), [state register ST01–ST09](../domain/rp08-model-contracts.md).

## State machines

| Object | States | Watch for |
| --- | --- | --- |
| Goal ST01 | active, paused, closed | Reopen is allowed; paused/closed goals receive no active reminders |
| Action ST02 | planned, in_progress, blocked, paused, completed, skipped | Pause must remember the previous state; completing needs a result in the same transaction; reopening keeps results |
| Inference run ST03 | pending → succeeded, failed, canceled | Terminal never returns to pending; timeout is `failed` + `timed_out` |
| Mapping decision ST04 | unreviewed, confirmed, corrected, rejected | Append a decision; the latest wins; rejected is excluded from the basis |
| Assessment currentness ST05 | current, stale, historical, redacted | No timer decay; stale never becomes current again |
| Criterion version ST06 | draft, published, retired | Published content is immutable; editing a draft invalidates its review |
| Reminder ST07 | enabled, paused, disabled | Email opt-in is separate and off by default |
| Delivery ST08 | pending, submitted, failed, unknown, suppressed | Never auto-resend `unknown`; reconcile first |
| Deletion ST09 | available → access_stopped → purged → marker_only | Block reads before acknowledging, purge within 24 hours |

## Modules and endpoint inventory

A module here is a business area used for naming and ownership. The code is [packaged by layer](conventions.md#layout).

Routes are under `/api/v1`. **C** means an OpenAPI contract exists; everything else has only the RP10 row and needs [a contract first](contract-first.md). 35 of 52 operations have one: six at 1.0.0 and 29 [proposed at 0.1.0](../../contracts/README.md), pending review by Khánh. [PENDING](../../contracts/PENDING.md) says why the other 17 are not written and what the UI needs beyond this list.

| Module | Use cases, FR | Operations |
| --- | --- | --- |
| `account` | UC00 · FR01 | `POST /accounts`, `POST /sessions`, `DELETE /sessions/current`, `POST /recoveries`, `POST /recoveries/{id}/confirm` |
| `catalog` | UC07, UC11, UC01 · FR03, FR12, FR15 | **C** `GET /catalog/criteria`; operator, all **C**: `POST /catalog/criteria`, `POST /catalog/criteria/{id}/versions`, `PATCH /catalog/versions/{id}`, `POST /catalog/versions/{id}/reviews`, `…/publish`, `…/retire`; owner, all **C**: `POST /personal-criteria`, `POST` and `GET /personal-criteria/{id}/versions` |
| `goal` | UC01 · FR02 | All **C**: `POST /goals`, `GET /goals`, `GET /goals/{id}`, `PATCH /goals/{id}`, `POST /goals/{id}/transitions` |
| `evidence` | UC02, UC10 · FR04, FR11 | All **C**: `GET` and `POST /goals/{id}/evidence`, `GET /evidence/{id}/revisions`, `PATCH /evidence/{id}` |
| `inference` | UC03, UC04 read · FR05–FR07 | **C** `POST /goals/{id}/inference-runs` (assessment only), **C** `GET /inference-runs/{id}`, **C** `POST /inference-runs/{id}/cancel`, `POST /mapping-proposals/{id}/decisions`, `GET /goals/{id}/assessments`, **C** `GET /assessments/{id}/gaps`, **C** `POST /assessments/{id}/disputes` |
| `planning` | UC04–UC06 · FR07–FR10, FR16 | **C** `POST /goals/{id}/priorities`, **C** `POST /goals/{id}/plan-revisions` (append one step), **C** `GET` and (not written) `POST /goals/{id}/actions`, **C** `PATCH /actions/{id}`, **C** `POST /actions/{id}/transitions`, `POST /actions/{id}/results`, `POST /suggestions/{id}/feedback`, `POST /goals/{id}/reviews`, `GET /goals/{id}/history`, `GET /goals/{id}/resume` |
| `lifecycle` | UC08a, UC09 · FR01, FR13 | **C** `GET` and `PUT /goals/{id}/reminder`, `GET /checkpoints`, **C** `GET /reminders/{id}/deliveries`, **C** `POST /exports`, **C** `GET /exports/{id}`, **C** `GET /exports/{id}/download`, `POST /deletion-previews`, `POST /deletion-requests`, `GET /deletion-requests/{id}` |

FR14 (automatic import) is excluded: a reference link is stored as text and never fetched.

First slice, from the report: goal with SWE-TST-02 → evidence revision → asynchronous assessment through the fake adapter → R1–R3 → dispute, or priority and one saved step. It must also show restart mid-job, a new evidence revision mid-run, provider timeout and cross-owner `404`.

## Who builds what

RP13 assigns backend, migrations, auth and the main APIs (including creating and reading jobs) to Nam, and frontend plus the first inference processing (retry, restart, writing results) to Khánh. The seam is the `job` table and the [assessment fixture](../../contracts/assessment/README.md). Agree before changing either.

## Specification gaps found while mapping

Raise the relevant row when its slice starts. Do not settle it silently in code.

| Gap | Where it shows |
| --- | --- |
| Session transport, CSRF and the `WWW-Authenticate` value are deferred to an account contract that does not exist yet. Nam and Khánh decide this together (pending 2026-12-22) | Every contract; UC00 |
| `observed_unmet` is a gap kind in the UC04 contract and FR07-AC01, but the RP11 condition finding is only `supported`, `missing` or `conflicting`, so nothing can produce it | `contracts/uc04`, RP11 §2 |
| ST02 lists `complete` only from `in_progress`, while its review note allows direct completion of work done off-platform | ST02, FR08-AC04 |
| Only `taskKind: assessment` has a contract; mapping and plan runs do not | UC03, UC05 |
| No operation for: revising or removing feedback (FR10-AC02), reordering priorities (FR07-AC03), reordering or splitting actions (FR08-AC02), archiving a personal criterion (FR12-AC05), saving a draft response (FR16-AC02), listing catalog drafts for an operator (UC07-M01) | RP10 §3 |
| Response when `If-Match` is absent is unspecified. The proposed contracts assume `400 invalid_request` | All `PATCH`, UC08a `PUT` |
| Receipt retention, email provider, unknown-delivery reconciliation, status access after account deletion, and a deletion-marker source that survives restore are open | RP13–RP16 handoff |
| RP10's sample inference body omits `mappingDecisionIds`, which the OpenAPI requires | The OpenAPI wins |
