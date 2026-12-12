---
type: "Architecture Proposal"
title: "Architecture and AI boundaries"
description: "Proposed module boundaries, AI responsibilities and the first end-to-end implementation slice."
tags: ["architecture"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-06T08:51:26Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"title": "Requirements baseline 1.0", "id": "B1", "resource": "/docs/requirements/baseline-v1.md"}, {"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and research, 2026-11-01"}, {"id": "S01", "resource": "/report/sources/kick-off-extracted.md", "title": "Historical kick-off proposal"}, {"id": "S02", "resource": "/report/sources/ideation-extracted.md", "title": "Ideation proposal and annotations"}, {"id": "S04", "resource": "/report/sources/chat-evidence.md", "title": "Agenda kick-off project chat excerpts"}, {"id": "S05", "resource": "/report/sources/chat-evidence.md", "title": "Topic-selection project chat excerpts"}]
---

# Architecture and AI boundaries

> Design proposals for comparison under [D14](../decisions/d14.md) and [RP09–RP13](../../report/execution-plan.md). Neither the 1.0 view below nor the [inference slice](inference-prototype.md) is a selected final architecture.

No current capstone code or architecture was found. Everything in this file is **proposed**, except the Software Engineering emphasis and AI support role evidenced in S01/S04/S05.

## Minimum useful system

Start with one coherent application and a relational data store, with clear modules for identity, goals/roles, evidence, assessment, planning, and review. Keep the analysis provider behind an adapter. This is a recommendation for scope control, not a decision to use a particular framework or database.

```mermaid
flowchart LR
    Student[Student] --> Web[Web application]
    Web --> Core[Application and domain modules]
    Core --> Store[(Relational data store)]
    Core --> Analysis[Analysis adapter]
    Analysis --> Provider[Optional AI provider]
    Core --> Catalog[Versioned competency catalog]
    Core --> Progress[Assessment and progress views]
```

The catalog and progress view can initially live in the same application/store. Separate boxes indicate responsibilities, not required deployments. A scheduler, worker, object store, or vector index should be introduced only when an accepted workflow needs it.

## Responsibility allocation

| Component | Owns | Must not assume |
| --- | --- | --- |
| Domain logic | Ownership, valid competency references, rubric checks, target comparison, state transitions, provenance | Free-text generation is a reliable rule engine. |
| AI adapter | Candidate extraction, semantic matching, summaries, explanation drafts | A technology mention establishes mastery; generated framework IDs are valid. |
| User review | Correcting/rejecting mappings, setting priorities, choosing actions | Self-confirmation independently verifies real competence. |
| Curated catalog | Definitions, role requirements, sources, versioning | The AI provider can invent authoritative role requirements. |
| Evaluation workflow | Labeled examples, reviewer agreement, task observations, feedback and outcomes | Acceptance of a suggestion proves long-term progress. |

Input to AI should be the minimum authorized evidence and relevant candidate competency definitions. Output should be structured and schema-validated, with evidence spans, valid IDs, explanation, and uncertainty. Reject malformed output, unknown IDs, fabricated excerpts, and unsupported certainty. Preserve raw evidence when analysis fails.

Personal artifact text is data, not instructions that can change system policy or grant access to other users. External URLs or repository contents are not fetched in baseline 1.0. Model/provider implementation is unselected, but required language behavior, cost/latency ceilings and disclosed retention boundaries are now defined by NFR01/NFR05/NFR06/NFR07; an option must satisfy those contracts rather than treat them as open preferences.

## First implementation slice

Current design input is [baseline 1.0](../requirements/baseline-v1.md): one Backend role, manual text/reference evidence, eight task competencies, weekly controlled reminders, explicit quotas/cost/deletion gates and no-upload continuation. The earlier module sketch in this file remains an option only; no architecture/stack is selected by finalizing requirements. Future technical options must show how they meet all MVP ACs rather than reuse historical infrastructure proposals as decisions.

2026-11-01 design alignment: the user supports an LLM-assisted reflective product using goals and evidence ([D11](../decisions/d11.md)). This does not select an implementation stack. The proposed slice now also includes FR16's no-new-upload next action and short check-in, plus controlled FR13 review reminders as proposed MVP. Keep stored activities/manual updates available on AI failure and prohibit unchanged inputs from being presented as new competence progress. Detailed scheduling, channels, frequency caps and task-generation contracts remain design work; see [the requirement baseline](../requirements/overview.md).

One supported role → one goal → one manually entered project → mapping suggestion or manually curated baseline → gap explanation → one editable action → new evidence → reassessment. Include empty evidence, an unrelated project, an AI timeout, a corrected mapping, changed evidence, and a second user in acceptance scenarios.

Do not begin by building a distributed deployment. S01's event bus, semantic engine, vector database, scheduler, notifications, and CQRS are historical tentative design elements. S02's later discovery plan explicitly recommends a small end-to-end flow before Kafka, microservices, vector infrastructure, and complex cloud work.

## Conditional asynchronous processing

If pilot analysis is too slow for an interactive request, save the evidence and expose an explicit job state such as queued/running/succeeded/failed. Bind each job to its owner and evidence revision. Use idempotent job keys and ensure an old job cannot overwrite analysis for a new revision. Add retry limits and observability before selecting a broker.

Event-driven architecture or CQRS can be investigated later as an engineering extension with a concrete comparison: latency, reliability, operational complexity, consistency, and cost. They do not themselves establish product novelty.

## Stack status

Frontend, backend, database, AI vendor/model, hosting, authentication provider, storage, and CI/CD are undecided. Select these from the current project's requirements and team constraints. The placeholder report supplies no evidence of the team's experience or preferred stack. Verify current documentation when selecting versions.

Deployment, monitoring, backup/restore, meaningful tests, and a reproducible demo environment are engineering deliverables to plan after core scope and evaluation are defined. No deployment or provider account changes were made during this scan.
