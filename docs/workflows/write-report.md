---
type: "Playbook"
title: "Maintain the Vietnamese project report"
description: "Write Vietnamese report material from canonical project evidence while preserving the LaTeX skeleton and traceability."
tags: ["team-workflow"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:19:58+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 review and source-only reporting workflow"}, {"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User project workflow instructions"}]
---

# Maintain the Vietnamese project report

Use for writing or revising report prose, traceability, figures or LaTeX sections. Technical workflow instructions stay English; the report output stays Vietnamese.

Read [shared rules](../governance/team-rules.md), the requested report section and the relevant canonical [requirements](../requirements/index.md) or [decisions](../decisions/index.md). Use the [report guide](../../report/README.md) to find the relevant section in main.tex. Preserve the existing section organization unless the task asks to change it.

Edit the current self-contained LaTeX directly in [main.tex](../../report/main.tex). Use [the execution plan](../../report/execution-plan.md) and D14 for full-product coverage; the historical 1.0/1.1 drafts are inputs to review, not final scope contracts. Keep sprint boundaries in the implementation plan rather than labeling the report a prototype version. Do not reuse any old-project body, images, team, URLs or technology choices.

Write connected Vietnamese academic prose with explicit scope and evidence. Keep proposed methods in proposal tense; only report interviews, sample sizes, results, approvals or benchmarks that have retained evidence. Apply [the academic reference policy](../references/academic-reference-policy.md): cite external knowledge supporting the actual claim, explain project decisions with rationale, and report own results through methods/tables. Kickoff, personal code, internal rubrics, baselines and schedules must not appear as scholarly citations. Internal provenance remains in the knowledge base only.

When a report edit changes a requirement's meaning, update its canonical English record and traceability or flag the decision that needs resolution. Do not let a translation silently redefine the product.

Review links, citations and consistency with the canonical English requirements. Check source dependencies, citations, labels and structure only. Under [D16](../decisions/d16.md), do not compile/render or install/fetch LaTeX tools. The user compiles in Prism. Edit main.tex directly; put any external images in descriptive subfolders under report/images and list files for upload. Embedded TikZ needs no separate asset.


For activity figures follow the [named-swimlane drawing standard](../governance/activity-diagram-standard.md). Under D30, RP08 is prepared in full in main.tex for user platform compilation/review; later milestones retain normal paired review. Do not reintroduce an advance per-diagram gate for RP08.
