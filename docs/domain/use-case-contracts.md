---
type: "Use Case Contract"
title: "Use case inventory and interaction boundaries"
description: "RP07 stable UC identities, actors, flow conventions and full-product coverage."
tags: ["requirements", "RP07"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T08:33:30+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D25", "resource": "/docs/decisions/d25.md", "title": "RP06 approved baseline"}, {"id": "FR", "resource": "/docs/requirements/functional/index.md", "title": "Approved functional contracts"}, {"id": "NFR", "resource": "/docs/requirements/quality/index.md", "title": "Approved quality baseline"}, {"id": "SOURCE", "resource": "/docs/references/rp07-use-case-evidence.md", "title": "Inspected modeling sources"}]
---

# Use case inventory and interaction boundaries

RP07 approved under [D27](../decisions/d27.md). [D28](../decisions/d28.md) resumes RP08; [analysis models](rp08-model-contracts.md) are pending individual review. FR and NFR acceptance text remains unchanged. The twelve identifiers inherited from preliminary traceability are retained as **use-case families**: a family may expose independently invoked operations/variants, not one compulsory transaction (e.g. export versus delete, mapping versus assessment). This makes account/lifecycle details explicit without inventing a long chain of mandatory included use cases. If a later UI/API design separates operations, keep family/variant identity traceable.

The complete numbered, user-facing flow specification is maintained in the [Vietnamese RP07 review](../../report/research/rp07-use-cases.md) and synchronized into main.tex. This English contract defines actor/flow semantics and the inventory; the approved FR/NFR are the acceptance authority if a draft flow conflicts. No FR is added or dropped by drawing a diagram.

| UC | Goal | Actor roles | Functional scope | Quality drivers |
| --- | --- | --- | --- | --- |
| UC00 | Access and recover account | A01 | FR01 | NFR01/03/05/08 |
| UC01 | Define goal and select criteria | A01 | FR02/03/12 | NFR01/02/04/05 |
| UC02 | Manage supplied evidence | A01 | FR04/11 | NFR01/02/04/05/07 |
| UC03 | Review mapping and interpret evidence | A01; A03 optional | FR05/06 | NFR01/02/03/04/06/09 |
| UC04 | Inspect gaps and choose priorities | A01 | FR03/07 | NFR01/02/04/05/09 |
| UC05 | Plan actions and review usefulness | A01; A03 optional | FR08/10/12 | NFR01/02/03/04/05/06/09 |
| UC06 | Review results and continue after interruption | A01; A03 optional | FR02/06/08/09/10/11/13/16 | NFR01/02/03/04/05/07/09 |
| UC07 | Maintain and publish catalog | A02 | FR15 | NFR01/02/04/08/09 |
| UC08a | Control and deliver review reminders | A01; A04 for opted-in email | FR13 | NFR01/03/04/05/06/07 |
| UC09 | Export or delete private data | A01 | FR01/04 | NFR01/02/03/04/06/07 |
| UC10 | Record reflections and reported opinions | A01 | FR11 | NFR01/02/04/07/09 |
| UC11 | Define private criteria | A01 | FR12 | NFR01/02/04/07/09 |

**UC08b is excluded** with FR14/SC01–SC03: no import connector, remote fetch or sync actor/flow is committed. Mentor opinion entry is not mentor access/messaging. Scheduler is internal behavior, not an actor. A03/A04 participate only when selected inference/opted-in email requires them.

## Cross-cutting flow rules

- **G01 Authorization:** every private operation checks current owner/permission at entry and before exposing/committing protected results. UC00 establishes/reestablishes a session but is not mandatory included behavior on every call. A02 has no private-profile right. Losing authorization terminates protected work; reauthentication must recheck the target, not replay old privileges.
- **G02 Atomic observable outcome:** a success acknowledgement represents the committed outcome. Validation/processing failure preserves unrelated committed state and editable supplied input where still permitted. Retry of the same logical operation does not duplicate a result. A cancelled draft is not a completed business action.
- **G03 Revisions/currentness:** pin actual input/goal/criterion/mapping/method revisions; concurrent edits/deletion prevent stale promotion and redaction overrides historical display. Version mismatch requests reconciliation, never silent overwrite. Method-only reinterpretation is not learning progress.
- **G04 Bounded AI:** owner-triggered use, selected permitted input and declared provider boundary; admission/retries/deadline/cost follow approved NFR03/06. Invalid output or timeout is processing failure, distinct from a valid insufficient/conflicting result. Manual planning/review remains usable when AI is unavailable. Reference validity and semantic support are separate checks.
- **G05 Personal control:** current plan changes require owner review/choice, not automatic model acceptance. Completion, usefulness, mapping confirmation, skill interpretation and inactivity have separate meanings.
- **G06 Data lifecycle:** export/delete/backup/provider boundaries follow NFR07/NFR01. After acknowledged deletion, removed content cannot reappear through late runs, download, derived inputs, mixed narratives or restore. A handoff already made to an external service cannot be recalled by pretending local cancellation erased it.

Every UC applies G01–G03/G05–G06 where relevant; G04 applies only where inference is requested. These are shared flow contracts, not extra actors/use cases, security certifications or a selected architecture. The per-case exceptions specialize these rules. A validation error returns to the named editable step; a terminal unauthorized/deleted outcome does not return to a protected step.

## Diagrams and relation policy

UCD00: all twelve families and A01–A04. UCD01: access/goals/evidence/private criteria/lifecycle. UCD02: interpretation/planning/review/reflection. UCD03: catalog operations and review reminders. All four are external monochrome PNG/SVG files under report/images/use-cases, generated from a versioned manifest/renderer. main.tex includes PNGs; upload them to Prism with their relative paths. Group views reuse the same subject boundary and UC identity, not separate products/components.

Associations mean participation, not call direction or chronology. No include/extend is introduced merely because one workflow can lead to another. In this model there is no factored always-executed included use case or standalone optional extension with a declared extension point; variant branches remain textual. Model that relation only if such a reusable goal is genuinely extracted and its condition/extension point documented. UC03/05/06 have optional provider participation; that does not make the provider's processing a user-level use case by itself.

## Detailed-flow conventions and closure

M01…: numbered main success path within a chosen operation variant. A01…: alternative with guard, branch point and rejoin/terminal result. E01…: exception with preservation/recovery/terminal result. UC references in prose are navigation/delegation, not UML include relationships. Preconditions never require a successful analysis when a valid insufficient/empty/manual branch exists. Success guarantees and minimal guarantees are separate in the full specifications.

Every included FR AC maps to a concrete flow step in [the traceability matrix](../../report/requirement-traceability.md); cross-cutting guards do not replace that map. Full activity/sequence/state/domain diagrams follow RP08; components/data/API/inference/UI follow RP09–RP13; VF/VQ tests remain planned. Document review is not implemented or executed behavior.
