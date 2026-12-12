---
type: "Requirements Guide"
title: "Requirements overview"
description: "User needs, hypotheses, business rules and use cases linked to individual requirements."
tags: ["requirements"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Explicit RP03 approval"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/B approved and full design documentation required"}, {"id": "D17", "resource": "/docs/decisions/d17.md", "title": "RP01 approved and RP02 feasibility requested"}, {"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 accepted and source-only reporting workflow"}, {"id": "D15", "resource": "/docs/decisions/d15.md", "title": "RP00 audience, goal and personalization direction"}, {"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"resource": "/docs/requirements/baseline-v1.md", "id": "B1", "title": "Requirements baseline 1.0"}, {"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and research, 2026-11-01"}, {"id": "S01", "resource": "/report/sources/kick-off-extracted.md", "title": "Historical kick-off proposal"}, {"id": "S02", "resource": "/report/sources/ideation-extracted.md", "title": "Ideation proposal and annotations"}, {"id": "S04", "resource": "/report/sources/chat-evidence.md", "title": "Agenda kick-off project chat excerpts"}, {"id": "S05", "resource": "/report/sources/chat-evidence.md", "title": "Topic-selection project chat excerpts"}]
---

# Requirements overview

RP00–RP04 are approved; [D21](../decisions/d21.md) accepts the functional scope and 82 AC, without claiming implementation. [D23](../decisions/d23.md) accepts RP05 catalog/rubric semantics without independent calibration. [RP06](../../report/research/rp06-quality-requirements.md) now has all nine NFRs and 42 AC approved under D25 under explicit measurement conditions. Use [individual FR records](functional/index.md), [the Vietnamese review](../../report/research/rp04-functional-requirements.md) and [current traceability](../../report/requirement-traceability.md). Previous 1.0/1.1 labels and old acceptance counts are historical.

## Approved functional scope and open specifications

Sixteen candidates are dispositioned under D21: fifteen included functional contracts (FR01–FR13, FR15–FR16), one approved exclusion (FR14 automatic linked import). Approval does not mean implemented. Multiple independent goals, bounded owner-entered opinions/private criteria and optional email are accepted scope choices. No scope is reduced according to sprint completion; every eventual commitment needs full design/diagram/verification coverage.

## User needs

| Need | Learner question | Evidence boundary |
| --- | --- | --- |
| UN01 | What does my development goal mean in observable terms? | Product need; local prevalence unmeasured |
| UN02 | What have I done and what is its source/context? | User-supplied data; authenticity not independently established |
| UN03 | What is supported, unclear or incomplete relative to my goal? | Qualified interpretation, not certification |
| UN04 | What concrete action can I choose within my context? | Usefulness/feasibility need evaluation |
| UN05 | What changed, and how do I review or continue? | Activity/feedback/evidence/skill outcomes remain separate |

Earlier H01–H09 records remain historical research hypotheses, not completed discovery. Source foundations are retained in [the RP04 ledger](../references/rp04-functional-evidence.md).

## Approved actor/domain contract

[Behavior contracts](../domain/behavior-contracts.md) define A01–A04, T01–T14 and BR01–BR16 under D19. Conditional roles remain conditional. No catalog role grants private-evidence access; no LLM output grants authority. RP04 acceptance text operationalizes those rules without changing their approved meaning.

## Preliminary UC relationships

| ID | Proposed purpose | FR |
| --- | --- | --- |
| UC00 | Account access/recovery | FR01 |
| UC01 | Goals/context and criterion selection | FR02, FR03, FR12 |
| UC02 | Evidence | FR04, FR11 |
| UC03 | Mapping review and interpretation | FR05, FR06 |
| UC04 | Gaps/priorities | FR03, FR07 |
| UC05 | Plans and usefulness | FR08, FR10, FR12 |
| UC06 | Review/reassessment/continuation | FR02, FR06, FR08, FR09, FR10, FR11, FR13, FR16 |
| UC07 | Catalog operations | FR15 |
| UC08a | Review reminders | FR13 |
| UC08b | Automatic import — not selected | FR14 |
| UC09 | Export/deletion | FR01, FR04 |
| UC10 | Reflections/outside opinions | FR11 |
| UC11 | Personal criteria | FR12 |

## Explicit synchronization gaps

Functional FR/AC text and report traceability are revised for RP04. UC descriptions/diagrams are not complete until RP07–RP08; source/rubric semantics are accepted under D23; content publication remains open and numerical NFR targets are approved at RP06 under D25. Old NFR numeric ACs, AT groups, model/rubric drafts and appendices must not silently constrain the approved functional contract or replace the RP06 proposal. [The new functional verification plan](../research/functional-verification-plan.md) covers approved behavior groups only, not executed tests.

Design/provider/data/API/UI and deployment choices remain later milestones. The [completeness register](../project/report-completeness.md) tracks missing artifacts independently from implementation. D21 records completed RP04 review; the RP07 flow/diagram details require user review.
