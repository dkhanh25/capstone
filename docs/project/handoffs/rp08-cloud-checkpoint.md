---
type: "Handoff"
title: "RP08 report review and RP09 walkthrough"
description: "Portable context for resuming the capstone checkpoint walkthrough in a new session."
tags: ["handoff", "RP08", "RP09"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-17T05:27:17Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D30", "resource": "/docs/decisions/d30.md", "title": "RP08 review procedure"}, {"id": "PLAN", "resource": "/report/execution-plan.md", "title": "Report execution plan"}]
---

# RP08 report review and RP09 walkthrough

## Task and intended outcome

Resume the capstone checkpoint walkthrough from a new session. Conduct the walkthrough and draft report prose in Vietnamese. Start with [AGENTS.md](../../../AGENTS.md), the [bundle index](../../../index.md) and the [current review checkpoint](../../../REVIEW.md).

## Current state and evidence

- RP00–RP07 were approved. RP08 has 35 analysis views and is ready for review of the compiled report under [D30](../../decisions/d30.md). Human approval of RP08 is pending.
- The report source is [main.tex](../../../report/main.tex). Use the [RP08 review worksheet](../../../report/research/rp08-diagram-review.md) and [Prism upload instructions](../../../report/PRISM-README.md). The [diagram sources and report assets](../../../report/diagrams/rp08/README.md) are in the repository. The upload copy can be regenerated from those sources.
- The compiled PDF and layout review have not been verified in this handoff. The user compiles in Prism. Architecture and the subsequent design checkpoints remain open.

## Next concrete action

Ask whether the user has the compiled RP08 report ready. Use the worksheet to walk through the report and record their feedback. After explicit RP08 approval, open RP09 in the [execution plan](../../../report/execution-plan.md#rp09--kiến-trúc-theo-driver-và-phương-án-thay-thế), identify the architecture drivers from the approved FR/NFR, and review the alternatives with the user before recording a selection.

## Review and ownership

No new reviewer or owner was assigned for this transfer.
