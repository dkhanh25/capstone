---
type: "Acceptance Specification"
title: "Baseline 1.0 acceptance catalog"
description: "Scenario groups and complete requirement-to-acceptance coverage, without claiming executed tests."
tags: ["requirements", "evaluation"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T17:00:18Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "B1", "resource": "/docs/requirements/baseline-v1.md", "title": "Requirements baseline 1.0"}]
x-baseline-version: "1.0"
x-specification-state: "baselined"
---

# Baseline 1.0 acceptance catalog

> Historical input pending its milestone. [RP04 FR proposal](../requirements/functional/index.md) is current for functional review; old fixed catalog/count/cadence/AT conditions are not current authority.

> Historical baseline protocol, not current AC text/coverage. [RP04 verification proposal](functional-verification-plan.md) and [current traceability](../../report/requirement-traceability.md) replace its functional authority. Old numerical targets/AT counts need RP06/RP14 review; no prior test execution or release approval is inferred.

This is a test specification, not executed test evidence. All MVP acceptance conditions must pass; deferred FR11/FR12/FR14 have no v1.0 release gate. Canonical AC text is in each requirement; scenario rows organize verification and do not replace conditions.

## Scenario catalog

| ID | Scenario | Required variants | Requirements |
| --- | --- | --- | --- |
| AT01 | Account boundaries | Register/sign-in/recover/sign-out, anonymous/private access, two distinct owners, protected export and deletion confirmation. | FR01, NFR01 |
| AT02 | Goal and catalog | Create the sole active Backend goal, optional fields, unsupported version, focus revision, explicit migration and archived goal. | FR02–FR03, FR15, NFR04 |
| AT03 | Evidence limits and preservation | All five input types; link-only/no fetch; 10,000-character/five-link/100-item limits; revision and duplicate notice; failed save preserves input. | FR04, NFR03 |
| AT04 | Mapping review and adversarial output | Unrelated/empty text, valid span, fabricated span, unknown criterion, instruction injection, confirm/correct/reject-all and provisional state. | FR05–FR06, NFR01–NFR02, NFR09 |
| AT05 | Assessment and rubric | All four support states; independent attribution; all/partial/no supported levels; team work, tutorial, technical notes and coding practice; no readiness score. | FR03, FR06–FR07, NFR02, NFR09 |
| AT06 | Plan and usefulness | One to three grounded proposals, five-active cap, optional time, reordering/manual creation/split/pause/reject, missing course link, usefulness edit/remove. | FR07–FR08, FR10, NFR02 |
| AT07 | Review and re-entry | Short draft, blocked/not-started, no new upload, no goal/evidence, stored starter task, inactivity, click-only and return to saved work. | FR09, FR16, NFR03 |
| AT08 | History and changed conditions | New evidence versus unchanged rerun; corrected mapping, goal/rubric migration, partial-scope assessment and non-equivalent comparisons. | FR05–FR09, NFR02, NFR04 |
| AT09 | Reminder lifecycle | Explicit enable, weekly day/time/timezone, rolling seven-day cap, one checkpoint/email, snooze, no backlog, dispatch recheck, failure/dedup and neutral content. | FR13, FR16, NFR01 |
| AT10 | AI outage, quotas and concurrency | Timeout, malformed response, two-attempt/90-second limit, late completion, duplicate action, one-active-account, 20-start quota and provider cost reservations. | FR05–FR06, FR08–FR09, FR16, NFR03, NFR06 |
| AT11 | Deletion and restore race | Delete evidence/account while processing; mixed-input narrative redaction, export expiry, cancellation, 24-hour active purge, 30-day backup expiry and deletion replay. | FR01, FR04, FR09, FR13, NFR01, NFR04, NFR07 |
| AT12 | Catalog publication | Eight competencies/24 L2 conditions, references/reuse/reviewer/date, duplicate/missing IDs, local-label attribution, draft/publication/retire/version pinning. | FR03, FR15, NFR02, NFR08 |
| AT13 | Usability and presentation | Five authorized internship-preparing participants, first-loop/return tasks, 4/5 targets, understanding checks; declared browsers/viewports and keyboard/labels/errors. | NFR05, FR02–FR10, FR16 |
| AT14 | Capacity and observability | 10 simultaneous sessions, 10-minute ≥100-operation run and pilot record limits; declare network/hardware/build, p50/p95/failures, reservations versus actual costs. | NFR03, NFR06 |
| AT15 | Portability and recovery | Deterministic versus selected live analysis contract, catalog evolution, actual operating instructions when source exists; timed restore on declared fixtures. | NFR07–NFR08 |
| AT16 | Held-out semantic evaluation | Freeze ≥40 held-out evidence units with per-competency coverage; two independent annotations/disagreement resolution, initial mappings before correction, ≥20 action cases. | NFR09, FR05–FR08 |

## Complete AC coverage

Ranges below are inclusive, including every numbered AC in the canonical record. Each scenario must be expanded into executable/manual checks for all referenced conditions during implementation; no scenario is marked passed here.

| Requirement | Conditions | Scenario group | Release disposition |
| --- | --- | --- | --- |
| [FR01](../requirements/functional/fr01.md) | FR01-AC01 through FR01-AC05 | AT01, AT11 | MVP gate |
| [FR02](../requirements/functional/fr02.md) | FR02-AC01 through FR02-AC04 | AT02, AT13 | MVP gate |
| [FR03](../requirements/functional/fr03.md) | FR03-AC01 through FR03-AC04 | AT02, AT05, AT12 | MVP gate |
| [FR04](../requirements/functional/fr04.md) | FR04-AC01 through FR04-AC05 | AT03, AT11 | MVP gate |
| [FR05](../requirements/functional/fr05.md) | FR05-AC01 through FR05-AC05 | AT04, AT08, AT10 | MVP gate |
| [FR06](../requirements/functional/fr06.md) | FR06-AC01 through FR06-AC05 | AT04, AT05, AT08, AT10 | MVP gate |
| [FR07](../requirements/functional/fr07.md) | FR07-AC01 through FR07-AC05 | AT05, AT06, AT08 | MVP gate |
| [FR08](../requirements/functional/fr08.md) | FR08-AC01 through FR08-AC05 | AT06, AT10 | MVP gate |
| [FR09](../requirements/functional/fr09.md) | FR09-AC01 through FR09-AC05 | AT07, AT08, AT11 | MVP gate |
| [FR10](../requirements/functional/fr10.md) | FR10-AC01 through FR10-AC04 | AT06 | MVP gate |
| [FR11](../requirements/functional/fr11.md) | FR11-AC01 through FR11-AC03 | Deferred | Excluded from v1.0 |
| [FR12](../requirements/functional/fr12.md) | FR12-AC01 through FR12-AC03 | Deferred | Excluded from v1.0 |
| [FR13](../requirements/functional/fr13.md) | FR13-AC01 through FR13-AC05 | AT09, AT11 | MVP gate |
| [FR14](../requirements/functional/fr14.md) | FR14-AC01 through FR14-AC03 | Deferred | Excluded from v1.0 |
| [FR15](../requirements/functional/fr15.md) | FR15-AC01 through FR15-AC05 | AT02, AT12 | MVP gate |
| [FR16](../requirements/functional/fr16.md) | FR16-AC01 through FR16-AC05 | AT07, AT09, AT10 | MVP gate |
| [NFR01](../requirements/quality/nfr01.md) | NFR01-AC01 through NFR01-AC04 | AT01, AT04, AT09, AT11 | MVP gate |
| [NFR02](../requirements/quality/nfr02.md) | NFR02-AC01 through NFR02-AC04 | AT04, AT05, AT06, AT08, AT12 | MVP gate |
| [NFR03](../requirements/quality/nfr03.md) | NFR03-AC01 through NFR03-AC04 | AT03, AT07, AT10, AT14 | MVP gate |
| [NFR04](../requirements/quality/nfr04.md) | NFR04-AC01 through NFR04-AC04 | AT02, AT08, AT11 | MVP gate |
| [NFR05](../requirements/quality/nfr05.md) | NFR05-AC01 through NFR05-AC04 | AT13 | MVP gate |
| [NFR06](../requirements/quality/nfr06.md) | NFR06-AC01 through NFR06-AC05 | AT10, AT14 | MVP gate |
| [NFR07](../requirements/quality/nfr07.md) | NFR07-AC01 through NFR07-AC05 | AT11, AT15 | MVP gate |
| [NFR08](../requirements/quality/nfr08.md) | NFR08-AC01 through NFR08-AC04 | AT12, AT15 | MVP gate |
| [NFR09](../requirements/quality/nfr09.md) | NFR09-AC01 through NFR09-AC05 | AT04, AT05, AT16 | MVP gate |

## Evaluation protocol

For each run retain build, date, actual tester/role, fixture or consented anonymized participant ID, input/catalog/rubric/model/rate versions, condition IDs, expected/observed output, pass/fail and deviations. Security/lifecycle/invalid-reference gates cannot be traded for an average quality score.

Semantic evaluation under NFR09 uses initial machine outputs, a frozen held-out set disjoint from development cases and two independent project contributors' labels before adjudication. Publish TP/FP/FN, micro-precision/recall, per-competency opportunity counts, disagreement and dataset composition; no imputed missing result is success. Declare synthetic material explicitly; synthetic-only tests do not establish real student usefulness. No named human reviewer or completed annotation is inferred by writing this protocol.

Usability under NFR05 requires five consenting target users, declared tasks, assistance logs and actual times. A technical dry run can precede recruitment, but does not replace the participant gate. Retention/learning effectiveness is a separate follow-up, not a guaranteed threshold required to begin architecture. Do not contact participants through this task.

A release fails if a required AC fails or lacks evidence. An amended target needs a new baseline version and documented rationale before rerun; preserve earlier failures. Solution design may begin now against the frozen contracts while implementation/evaluation obligations remain visible.

## Baseline links

[Baseline 1.0](../requirements/baseline-v1.md) · [rubric contract](../domain/backend-rubric-v1.md) · [research plan](plan.md) · [Vietnamese traceability](../../report/requirement-traceability.md).

