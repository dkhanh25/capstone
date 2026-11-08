---
type: "Quality Requirement"
title: "NFR05 Usability and supported presentation"
description: "Usability and supported presentation."
tags: ["requirements"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-11-07T09:03:27.0404646Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","title":"Requirements baseline 1.0 and finalization authority","id":"B1"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"}]
x-project-id: "NFR05"
x-requirement-state: "proposed"
x-priority: "M"
x-baseline-version: "1.1"
x-specification-state: "baselined"
x-release-scope: "mvp"
---

# NFR05 Usability and supported presentation


## Prototype scope 1.1

Demonstrate the core loop and the insufficient-evidence explanation; a fixed sample size and time threshold are no longer demo gates. See [baseline 1.1](../baseline-v1-1.md). The detail below is retained for 1.0 traceability and does not gate the prototype.

## Historical baseline 1.0 detail

### Baseline and need

Version 1.0; MVP release gate. Needs: UN01–UN05. The numbers below are selected engineering/evaluation targets, not measured results or externally mandated standards.

### Requirement and acceptance conditions

- **NFR05-AC01** — Support the core workflow in Vietnamese, preserving standard technical terms/source titles. Test on recorded current stable Chrome and Edge at 1280×720 desktop and one mobile-browser viewport of 390×844; primary content/actions have no horizontal overflow at those widths.
- **NFR05-AC02** — All core inputs/actions can be reached by keyboard with visible focus and associated labels; errors identify the relevant field and retain input. Assessment states are distinguished by text, not color alone. This is a scoped accessibility target, not a certification claim.
- **NFR05-AC03** — In a five-participant internship-preparation usability test, at least four of five complete goal → one text evidence → mapping review → gap → saved next action without facilitator intervention within 15 minutes, excluding consent/setup. Actual AI waiting counts toward this end-to-end time.
- **NFR05-AC04** — At least four of five can correctly explain both an insufficient-evidence result and why completing an activity does not certify competence, using the study's predefined answer rubric. A short returning-user check-in takes at most three minutes for at least four of five.

### Verification

Record build, device/browser, tasks, completion, assistance, time and explanations. These are selected v1.0 acceptance targets, not empirical findings; recruitment and authorized consent are still required.

### Basis and boundaries

[Baseline 1.0](../baseline-v1.md) sets pilot assumptions under the user's finalization request. [The research record](../../references/elicitation-2026-11-01.md) supports the product rationale, not these numeric thresholds. Targets can change only with a documented baseline revision, condition and rationale; do not silently loosen them after a failure.

### Relationships

[Acceptance catalog](../../research/acceptance-v1.md) · [rubric contract](../../domain/backend-rubric-v1.md) · [requirements overview](../overview.md) · [Vietnamese traceability](../../../report/requirement-traceability.md).
