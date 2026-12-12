---
type: "Requirements Baseline"
title: "Requirements baseline 1.1"
description: "Focused prototype scope and acceptance."
tags: ["requirements"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-06T08:51:26Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"id": "B11", "resource": "/docs/decisions/d13.md", "title": "Scope refinement and design rationale"}]
---

# Requirements baseline 1.1

This records a historical prototype slice. Under [D14](../decisions/d14.md), it no longer defines the final product/report scope. Review all capabilities through [RP00–RP08](../../report/execution-plan.md) before selecting final acceptance conditions. [D13](../decisions/d13.md) records the user's direction; design defaults and proposed experiments are not implementation results.

## Product outcome

One Backend internship goal, manual evidence, and a narrow demonstration rubric (API, validation, integration testing: BE01, BE02, BE07). The visible loop is choose focus → manage evidence → review AI mapping → inspect assessment and gaps → save/edit a next action → resume → compare after new evidence. A private workspace and seeded rubric support that loop. No certification, training, fine-tuning or self-published model registry.

## Functional acceptance

| Record | Capability | Need | Prototype acceptance |
| --- | --- | --- | --- |
| [FR01](functional/fr01.md) | Private workspace | UN02–UN05 | Separate evidence and results by owner wherever accounts exist; deny cross-owner read and write. Export and account recovery lifecycle are deferred. |
| [FR02](functional/fr02.md) | Backend goal and focus | UN01 | Show the fixed Backend internship goal and allow selection of criteria to prioritize; no multi-role or scheduling flow. |
| [FR03](functional/fr03.md) | Rubric access | UN01 | Show criterion IDs, observable conditions, and a reference for the fixed demo subset BE01, BE02 and BE07; keep the broader catalog as an extension. |
| [FR04](functional/fr04.md) | Evidence and revisions | UN02 | Save/edit/remove manually supplied text or excerpts and optional reference URLs; URLs are not fetched. Record ownership and revision. Removing evidence makes dependent private content inaccessible and prevents reuse. |
| [FR05](functional/fr05.md) | Reviewable AI mapping | UN02–UN03 | Return criterion IDs with exact evidence spans; reject unknown IDs and invalid spans. The student can confirm, correct or reject a suggestion; keep model and user attribution separate. |
| [FR06](functional/fr06.md) | Qualified assessment | UN03 | Show supported, partial, insufficient or conflicting against the chosen observable criteria. Do not infer ability from missing evidence or equate mapping confirmation with verification. |
| [FR07](functional/fr07.md) | Explain gaps | UN03 | Show why the selected condition is supported or unresolved; link to evidence when present and distinguish missing evidence from observed shortcomings. |
| [FR08](functional/fr08.md) | Editable next action | UN04 | Save an editable small next action tied to an unresolved criterion, with an observable outcome or artifact; no multi-activity planner or state machine required. |
| [FR09](functional/fr09.md) | Compare assessments | UN05 | Run reassessment explicitly after a new revision. For the same rubric/method, show changed criterion status and its supporting change; label old results and avoid progress claims when the method changes. |
| [FR15](functional/fr15.md) | Seed rubric | UN01 | Load a versioned seed with valid criterion IDs and references. A checked repository seed is enough; no admin UI, publication workflow or migration UI. |
| [FR16](functional/fr16.md) | Resume and clarify | UN04–UN05 | Reopen the saved action or ask one targeted clarification from the existing evidence, without a new upload or mandatory AI call. Unchanged evidence is not new progress. |

FR10 feedback, FR11 self/peer ratings, FR12 custom competencies, FR13 reminders/email and FR14 linked import are deferred. 1.0 caps, publication/recovery workflows and full planning state machine are historical.

## Quality acceptance

| Record | Concern | Prototype disposition |
| --- | --- | --- |
| [NFR01](quality/nfr01.md) | Ownership and privacy | Authorize reads, writes and reuse by owner; no raw evidence in operational logs; use synthetic or appropriately authorized data for provider/evaluation. |
| [NFR02](quality/nfr02.md) | Provenance | Persist input revision, rubric/configuration and model identifier, validated spans, and the distinction between model suggestions and user corrections. |
| [NFR03](quality/nfr03.md) | Inference failure | A timeout, malformed output or provider failure must preserve input and expose a usable failure/retry state; attempts are bounded. |
| [NFR04](quality/nfr04.md) | Freshness | A new or removed revision cannot silently reuse prior derived context or display its analysis as current. A late response cannot overwrite a newer active revision. |
| [NFR05](quality/nfr05.md) | Usability smoke check | Demonstrate the core loop and the insufficient-evidence explanation; a fixed sample size and time threshold are no longer demo gates. |
| [NFR06](quality/nfr06.md) | Measure inference | Record elapsed time, failures and provider-reported token usage when available, with unknown values explicit; no monthly budget, concurrency SLA or fixed quotas as demo gates. |
| [NFR07](quality/nfr07.md) | Production lifecycle | Defer export, backup restore SLAs and production retention contracts. FR04/NFR01/NFR04 still govern removal, access and reuse in the prototype. |
| [NFR08](quality/nfr08.md) | Inference boundary | Keep deterministic checks outside the provider adapter; allow a fixture adapter for reproducible failure and workflow tests. |
| [NFR09](quality/nfr09.md) | Technical evaluation | Use a fixed labeled set separate from tuning, report criterion mapping precision/recall, evidence validity and insufficient-evidence errors; report actual sample size, limitations and unmeasured outcomes. No inherited numeric release threshold. |

## Next design slice

See [inference design and experiments](../architecture/inference-prototype.md). The reusable projection is an inference input, not a score cache or a full training/serving Feature Store. Keep model/provider and runtime selection open.
