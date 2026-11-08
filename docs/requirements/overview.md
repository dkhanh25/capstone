---
type: "Requirements Guide"
title: "Requirements overview"
description: "User needs, hypotheses, business rules and use cases linked to individual requirements."
tags: ["requirements"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:44:11Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","id":"B1","title":"Requirements baseline 1.0"},{"id":"U20261101","resource":"/docs/references/elicitation-2026-11-01.md","title":"User direction and research, 2026-11-01"},{"id":"S01","resource":"/report/sources/kick-off-extracted.md","title":"Historical kick-off proposal"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"},{"id":"S04","resource":"/report/sources/chat-evidence.md","title":"Agenda kick-off project chat excerpts"},{"id":"S05","resource":"/report/sources/chat-evidence.md","title":"Topic-selection project chat excerpts"}]
x-baseline-version: "1.0"
---

# Requirements overview

> Prototype scope 1.1: use [the current baseline](baseline-v1-1.md) for FR/NFR disposition and acceptance, and [inference design](../architecture/inference-prototype.md) for the technical slice. The mapping below is the 1.0 historical view.

[Baseline 1.0](baseline-v1.md) is the current complete working specification for solution design. It supersedes earlier scope/target suggestions, while human content review, research validation and implementation remain separate. `x-specification-state: baselined` means the requirement text is specified; `x-requirement-state: proposed` avoids inventing human sign-off. This distinction is intentional, not an unresolved behavior contract.

## Scope

Backend internship preparation, one active goal and eight sourced task competencies. **13 MVP FR, nine MVP NFR, three deferred FR.** M means required for v1.0 release; S/L means deferred (next/later), not optional hidden MVP work. The application stack and architecture are not selected here. [D11](../decisions/d11.md) provides human direction; [D12](../decisions/d12.md) records the assistant-selected defaults under the finalization request.

## User needs and research hypotheses

| Need | Student question | Hypothesis and evidence boundary |
| --- | --- | --- |
| UN01 | What does my target role involve? | H01: role names are difficult to translate into concrete behaviors; S02 hypothesis |
| UN02 | What have I shown in my work? | H02: relevant evidence is scattered; S02 hypothesis |
| UN03 | What remains uncertain or incomplete? | H03: self-assessment/gap prioritization are difficult; S02 hypothesis |
| UN04 | What should I do next? | H04: evidence-linked actions are useful; S02 hypothesis |
| UN05 | What changed and how do I continue? | H05: review supports continued development; S02 hypothesis |

H06: enough usable evidence can be entered with reasonable effort. H07: explanations are understandable/correctable. H08: new activities can produce stronger evidence. H09: a small grounded next action, short check-in and controlled review support meaningful return. All are hypotheses, not completed research. [The source record](../references/elicitation-2026-11-01.md) and [acceptance protocol](../research/acceptance-v1.md) define boundaries.

## Business rules

- BR01: technology mention does not establish skill or readiness.
- BR02: missing evidence is unknown, not zero ability; unselected evidence is outside scope, not absent.
- BR03: machine proposals, student corrections, self-report and submitted/observed artifacts retain separate attribution.
- BR04: valid IDs, access, quotas, versions and state transitions are explicit contracts, not unchecked generated prose.
- BR05: personal focus does not modify the shared published role/catalog; custom competencies are deferred.
- BR06: snapshots pin inputs/versions; deletion redaction takes precedence over immutability.
- BR07: completed activity, evidence coverage and task-depth support are different outcomes.
- BR08: estimates are scoped to target criteria, not universal certification or guaranteed hiring.
- BR09: inactivity, visits and reminder clicks change no competence estimate; method changes are reinterpretations.
- BR10: level origin and local labeling rationale are visible; source documentation does not endorse our L1–L4 bands.

## Actor and use-case map

| ID | Primary actor | Included FR | Trigger/outcome |
| --- | --- | --- | --- |
| UC01 Goal and role | Student | FR01–FR03 | Sign in and save one goal against a published version |
| UC02 Evidence | Student | FR04 | Save/edit/delete attributed text and reference links |
| UC03 Mapping and assessment | Student; analysis service | FR05–FR06 | Explicit analysis, association review, then qualified assessment |
| UC04 Gaps | Student | FR03, FR06–FR07 | Inspect target-relative explanations and choose priorities |
| UC05 Plan and feedback | Student | FR08, FR10 | Save/edit a grounded next action and optionally rate usefulness |
| UC06 Review and continue | Student | FR09–FR10, FR16 | Short check-in, next action or return after interruption; optional new evidence/reassessment |
| UC07 Catalog publication | Project operator | FR15 | Validate/review/publish a version; no admin UI required |
| UC08a Review reminders | Student; scheduler/email service | FR13 | Explicitly enable weekly reminders and control future delivery |
| UC08b Linked import | Deferred supporting source | FR14, deferred | Not part of v1.0 |
| UC09 Account data lifecycle | Student | FR01, FR04; NFR07 | Owner export and confirmed account/evidence deletion |

FR11/FR12 are deferred extensions, not prerequisites of UC02/UC01. Academic supervisor/external evaluator is a stakeholder, not automatically an app user; no mentor account or external messaging is implied. The operator is a controlled project role, not broad authorization to browse students' private evidence.

## Ready for the next stage

Read the [individual functional](functional/index.md) and [quality](quality/index.md) records for canonical ACs, [rubric](../domain/backend-rubric-v1.md) for interpretation, [acceptance catalog](../research/acceptance-v1.md) for full AC coverage, and [Vietnamese traceability](../../report/requirement-traceability.md) for the report view. Changes after this freeze need a version/rationale and affected-record synchronization. Research outcomes and architecture/provider decisions are tracked separately in [open work](../project/open-questions.md).
