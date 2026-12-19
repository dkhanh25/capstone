---
type: "Domain Model"
title: "Domain and data model"
description: "Proposed terminology, entities, assessment semantics and data provenance."
tags: ["domain"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T17:00:18Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/B approved and full design documentation required"}, {"id": "D17", "resource": "/docs/decisions/d17.md", "title": "RP01 approved and RP02 feasibility requested"}, {"resource": "/docs/requirements/baseline-v1.md", "id": "B1", "title": "Requirements baseline 1.0"}, {"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and research, 2026-11-01"}, {"id": "S01", "resource": "/report/sources/kick-off-extracted.md", "title": "Historical kick-off proposal"}, {"id": "S02", "resource": "/report/sources/ideation-extracted.md", "title": "Ideation proposal and annotations"}, {"id": "S04", "resource": "/report/sources/chat-evidence.md", "title": "Agenda kick-off project chat excerpts"}, {"id": "S05", "resource": "/report/sources/chat-evidence.md", "title": "Topic-selection project chat excerpts"}]
x-baseline-version: "1.0"
---

# Domain and data contracts

> Current RP08 analysis draft: [lifecycle and conceptual-domain contracts](rp08-model-contracts.md); pending individual review under D28/D29. The material below remains historical.

> Historical input pending its milestone. [RP04 FR proposal](../requirements/functional/index.md) is current for functional review; old fixed catalog/count/cadence/AT conditions are not current authority.

> Historical model, not current scope authority. [RP03 behavior contracts](behavior-contracts.md) are the current proposal for actor/term/rule review under [D18](../decisions/d18.md). Old role/count/cadence/retention constraints below remain historical; the new domain/class model is completed at RP08 after requirements.

This is a conceptual contract for [baseline 1.0](../requirements/baseline-v1.md), not a chosen database schema or implemented architecture. The [Backend rubric](backend-rubric-v1.md) is canonical for competency/task-level/support semantics.

| Concept | Required identity and meaning |
| --- | --- |
| User/workspace | Owns private goals, revisions, results, activities, reviews, feedback and reminder configuration; operator access is restricted |
| Goal revision | One active Backend internship goal; pinned role/catalog/rubric version, optional constraints and selected focus; previous goal revision/history retained |
| Catalog version | Published BE01–BE08 and 24 L2 target conditions, references/reuse state/local-label rationale and actual publication reviewer; immutable after publication |
| Evidence revision | Manual category/text/excerpt, contribution/context, reference links, attribution/date, owner and revision; reference links are not fetched |
| Mapping assertion | Exact evidence span, criterion ID, proposal/method version, confirmed/corrected/rejected decision and origin/time; confirmation is not competence verification |
| Assessment snapshot | Selected goal/criteria and input revisions, reviewed mappings, support states, scoped candidate/supported levels, original output and method versions; currentness is separate |
| Gap | A target-relative unresolved/contradictory condition with its evidence/uncertainty and suggested priority; not a permanent personal label |
| Plan/activity | Criterion/gap and content basis, task, reason, expected evidence, completion condition, order/state and optional constraints; at most five active |
| Review/task response | Brief attributed response or result/evidence link, blocked/not-started/paused state and optional reflection; may exist without a new artifact |
| Usefulness feedback | Owner/result-version-linked useful/not_useful and optional reason; preference is distinct from assessment |
| Reminder checkpoint | Goal/activity, chosen timezone/local time, due/snoozed/paused/dispatched/failed state, stable checkpoint identity and capped email submission; no missed backlog |
| AI operation | Owner, selected revisions, declared scope, request identity, method/model/rate version, reservation/actual usage and terminal status; canceled/deleted input cannot reappear |
| Export/deletion marker | Owner-scoped expiring export; minimal non-content deletion marker prevents restoration from reintroducing private content |

## Invariants

- Private data and all derived artifacts remain owner-scoped. An operator role for catalog maintenance does not grant general personal-data visibility.
- Empty input is unknown. Source attribution, support, task-depth estimate, activity progress and evidence coverage remain separate.
- Changing evidence, mapping, goal or published-version selection invalidates dependent current results before a successful current-result read. An older pinned result remains labeled historical/stale unless deletion requires redaction.
- Method/catalog differences identify reinterpretation; they cannot by themselves be labeled student learning.
- All mapping references and spans are validated. Generated prose cannot change permissions, budgets, valid IDs or the published catalog.
- Mixed-input content-bearing results are redacted on source deletion; minimal IDs/version/time markers may remain without original text or narrative. Deletion overrides snapshot immutability.
- New goals cannot choose unpublished/retired versions. Version migration is explicit and comparisons across changed targets display a limitation.
- FR11 custom rating workflow, FR12 custom competencies and FR14 integrations are deferred; no entities for those are required in the MVP schema.

## State contracts

Mapping: proposed → confirmed/corrected/rejected; correction preserves its parent proposal. Activity: planned/in_progress/blocked/completed/skipped/paused; completion records an outcome but changes no proficiency automatically. Assessment currentness: current/stale/historical/redacted. Support: supported/partial/insufficient/conflicting. AI operation: pending → succeeded/failed/canceled; timeout is a failure reason and late responses cannot overwrite current state.

Data structures, cardinality implementation, transport, storage technology and scheduling topology belong to later solution design. [NFR07](../requirements/quality/nfr07.md) defines the normative retention/recovery windows; no architecture can override them.
