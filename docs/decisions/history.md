---
type: "Decision History"
title: "Project decision history"
description: "Interpretation of historical proposals and conflicts across the project timeline."
tags: ["decisions"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:44:11Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"title":"Requirements baseline 1.0","id":"B1","resource":"/docs/requirements/baseline-v1.md"},{"id":"U20261101","resource":"/docs/references/elicitation-2026-11-01.md","title":"User direction and research, 2026-11-01"},{"id":"S01","resource":"/report/sources/kick-off-extracted.md","title":"Historical kick-off proposal"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"},{"id":"S04","resource":"/report/sources/chat-evidence.md","title":"Agenda kick-off project chat excerpts"},{"id":"S05","resource":"/report/sources/chat-evidence.md","title":"Topic-selection project chat excerpts"}]
---

# Project decision history

Individual [decision records](index.md) preserve the source and decision state. Historical choices do not approve current technical implementation. Dates are Asia/Bangkok.

## Decisions still open

The [baseline 1.0](../requirements/baseline-v1.md) working specification now fixes Backend MVP scope, eight task competencies/rubric, manual input formats/limits, review cadence, lifecycle and measurable acceptance targets. [D12](d12.md) records these assistant-selected defaults under the finalization request, separate from human sign-off. [D11](d11.md) remains the confirmed human direction. Actual input sufficiency, reviewed dataset publication and measured quality/effectiveness are validation obligations. AI provider, application architecture/stack, hosting/email implementation and official academic deadlines remain next-stage/administrative work; see [the register](../project/open-questions.md).

## How to interpret apparent conflicts

- S01 says personal retrospective; S02 considers two directions; S04 later selects C. Use C for current work.
- S01's academic note does not mean Option A was selected. The later explicit user decision resolves that question.
- S01 proposes event-driven processing/CQRS; the later discovery proposal advises starting with one small end-to-end flow. Neither is a committed infrastructure choice.
- S03 is reserved for the old structural placeholder and is excluded from project evidence. Its people, technologies, examples, requirements, figures, and links must not inform current project decisions.
- S02 annotations expand possibilities (custom competencies, feedback, imports). Presence in a note does not establish MVP inclusion or permission to access linked platforms.
