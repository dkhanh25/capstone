---
type: "Playbook"
title: "Maintain the Vietnamese project report"
description: "Write Vietnamese report material from canonical project evidence while preserving the LaTeX skeleton and traceability."
tags: ["team-workflow"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-08T17:22:54.039Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User project workflow instructions"}]
---

# Maintain the Vietnamese project report

Use for writing or revising report prose, traceability, figures or LaTeX sections. Technical workflow instructions stay English; the report output stays Vietnamese.

Read [shared rules](../governance/team-rules.md), the requested report section and the relevant canonical [requirements](../requirements/index.md) or [decisions](../decisions/index.md). Use the [report guide](../../report/README.md) to find the relevant section in main.tex. Preserve the existing section organization unless the task asks to change it.

Edit the current LaTeX directly in [main.tex](../../report/main.tex). Use the historical elicitation draft as context and check any carried-over claims against the current baseline. Do not reuse any old-project body, images, team, URLs or technology choices.

Write connected Vietnamese academic prose with explicit scope and evidence. Keep proposed methods in proposal tense; only report interviews, sample sizes, results, approvals or benchmarks that have retained evidence. Use current official references for external product/framework claims and record their retrieval context. Internal S/E IDs support traceability but are not final academic citations.

When a report edit changes a requirement's meaning, update its canonical English record and traceability or flag the decision that needs resolution. Do not let a translation silently redefine the product.

Review links, citations and consistency with the canonical English requirements. If LaTeX changed, verify dependencies and use an available compiler/preview; report an unavailable compiler accurately. A static check is not PDF compilation. Review the rendered result when the task produces a compiled report.
