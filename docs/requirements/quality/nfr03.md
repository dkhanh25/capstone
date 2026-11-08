---
type: "Quality Requirement"
title: "NFR03 Failure recovery and bounded analysis"
description: "Failure recovery and bounded analysis."
tags: ["requirements"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-11-07T09:03:27.0190358Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","title":"Requirements baseline 1.0 and finalization authority","id":"B1"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"}]
x-project-id: "NFR03"
x-requirement-state: "proposed"
x-priority: "M"
x-baseline-version: "1.1"
x-specification-state: "baselined"
x-release-scope: "mvp"
---

# NFR03 Failure recovery and bounded analysis


## Prototype scope 1.1

A timeout, malformed output or provider failure must preserve input and expose a usable failure/retry state; attempts are bounded. See [baseline 1.1](../baseline-v1-1.md). The detail below is retained for 1.0 traceability and does not gate the prototype.

## Historical baseline 1.0 detail

### Baseline and need

Version 1.0; MVP release gate. Needs: UN02–UN05. The numbers below are selected engineering/evaluation targets, not measured results or externally mandated standards.

### Requirement and acceptance conditions

- **NFR03-AC01** — During simulated provider outage, all core saved-record browsing/editing, manual planning/review, export and reminder controls remain available. Saved input and prior results are not lost, and failure is not displayed as success.
- **NFR03-AC02** — A requested AI operation acknowledges its pending state within two seconds at the NFR06 load and reaches succeeded or a visible failed/timed-out state within 90 seconds. The 90-second deadline covers at most two total provider attempts, not 90 seconds per attempt.
- **NFR03-AC03** — Retry is explicit after terminal failure and respects budget/quota caps. Duplicate request submission for the same operation identity cannot create duplicate successful user-visible assessments or activities.
- **NFR03-AC04** — Input deletion/revision, sign-out and canceled operations cannot expose deleted content or overwrite newer current state. A late provider response after cancellation/deadline is discarded or held non-current without resurfacing private deleted content.

### Verification

Inject timeout, network error, malformed JSON, unknown ID, concurrent edit/delete, duplicate submission and late completion. Verify preserved input, terminal state, one logical result and manual fallback.

### Basis and boundaries

[Baseline 1.0](../baseline-v1.md) sets pilot assumptions under the user's finalization request. [The research record](../../references/elicitation-2026-11-01.md) supports the product rationale, not these numeric thresholds. Targets can change only with a documented baseline revision, condition and rationale; do not silently loosen them after a failure.

### Relationships

[Acceptance catalog](../../research/acceptance-v1.md) · [rubric contract](../../domain/backend-rubric-v1.md) · [requirements overview](../overview.md) · [Vietnamese traceability](../../../report/requirement-traceability.md).
