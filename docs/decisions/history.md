---
type: "Decision History"
title: "Project decision history"
description: "Interpretation of historical proposals and conflicts across the project timeline."
tags: ["decisions"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:19:41Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/B approved and full design documentation required"}, {"id": "D15", "resource": "/docs/decisions/d15.md", "title": "RP00 audience, goal and personalization direction"}, {"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"title": "Requirements baseline 1.0", "id": "B1", "resource": "/docs/requirements/baseline-v1.md"}, {"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and research, 2026-11-01"}, {"id": "S01", "resource": "/report/sources/kick-off-extracted.md", "title": "Historical kick-off proposal"}, {"id": "S02", "resource": "/report/sources/ideation-extracted.md", "title": "Ideation proposal and annotations"}, {"id": "S04", "resource": "/report/sources/chat-evidence.md", "title": "Agenda kick-off project chat excerpts"}, {"id": "S05", "resource": "/report/sources/chat-evidence.md", "title": "Topic-selection project chat excerpts"}]
---

# Project decision history

Individual [decision records](index.md) preserve the source and decision state. Historical choices do not approve current technical implementation. Dates are Asia/Bangkok.

## Latest accepted review

[D18](d18.md) accepts RP02/direction B and requires complete specifications, designs and appropriate diagrams for every team commitment regardless of implementation progress. RP03 actor/domain proposals await review. The [completeness register](../project/report-completeness.md) tracks actual documentation gaps, not hypothetical implementation results.

## Current direction and open decisions

[D14](d14.md), 2026-12-06, supersedes the prototype-limited report scope under D13. Prepare one complete report for the agreed product; review requirements and design top-down before implementation. [The execution plan](../../report/execution-plan.md) and [open-work register](../project/open-questions.md) define pending scope, source, design and evaluation work.

[D15](d15.md) replaces the exclusive internship-audience boundary with goal-centered SWE development for students and working engineers; D11's evidence/uncertainty principles remain. RP00 mechanisms await review. D12 and D13 preserve earlier working defaults and prototype proposals; no final FR/NFR, stack, provider, empirical results or school approval is implied by those drafts. The full product inventory must be reviewed without silently restoring or excluding every old feature.

## How to interpret apparent conflicts

- S01 says personal retrospective; S02 considers two directions; S04 later selects C. Use C for current work.
- S01's academic note does not mean Option A was selected. The later explicit user decision resolves that question.
- S01 proposes event-driven processing/CQRS; the later discovery proposal advises starting with one small end-to-end flow. Neither is a committed infrastructure choice.
- S03 is reserved for the old structural placeholder and is excluded from project evidence. Its people, technologies, examples, requirements, figures, and links must not inform current project decisions.
- S02 annotations expand possibilities (custom competencies, feedback, imports). Presence in a note does not establish MVP inclusion or permission to access linked platforms.


## 2026-12-12 — RP04 accepted, RP05 proposed

[D21](d21.md) records explicit user approval of D20/RP04 (fifteen FR, 82 AC, FR14 excluded). [D22](d22.md) is a new proposal, not accepted by that approval; task labels and source adaptations remain subject to review.


## 2026-12-12 — RP05 accepted; RP06 proposed

[D23](d23.md) records explicit RP05 semantic approval, not independent review/publication or empirical calibration. [D24](d24.md) proposes nine quality scenarios, 42 AC and measurement profiles; its new numeric targets are pending review.


## 2026-12-12 — RP06 approved; RP07 proposed

[D25](d25.md) accepts the quality baseline; [D26](d26.md) proposes UC grouping/relations. Later implementation-driven target relaxation is allowed with original/revised conditions and evidence recorded, not automatic reduction now.
