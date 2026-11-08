---
type: "Quality Requirement"
title: "NFR02 Traceability and understandable results"
description: "Traceability and understandable results."
tags: ["requirements"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-11-07T09:03:27.0083496Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","title":"Requirements baseline 1.0 and finalization authority","id":"B1"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"}]
x-project-id: "NFR02"
x-requirement-state: "proposed"
x-priority: "M"
x-baseline-version: "1.1"
x-specification-state: "baselined"
x-release-scope: "mvp"
---

# NFR02 Traceability and understandable results


## Prototype scope 1.1

Persist input revision, rubric/configuration and model identifier, validated spans, and the distinction between model suggestions and user corrections. See [baseline 1.1](../baseline-v1-1.md). The detail below is retained for 1.0 traceability and does not gate the prototype.

## Historical baseline 1.0 detail

### Baseline and need

Version 1.0; MVP release gate. Needs: UN01–UN05. The numbers below are selected engineering/evaluation targets, not measured results or externally mandated standards.

### Requirement and acceptance conditions

- **NFR02-AC01** — Every persisted mapping, assessment and recommendation has an owner, creation time, goal/catalog/rubric and method/model version, input-revision references and original output or explicit manual-origin label. A sample of all release fixture results has 100% mandatory-field coverage.
- **NFR02-AC02** — Each evidence-grounded claim resolves to a valid criterion and an exact retained evidence span; missing/deleted inputs produce an explicit unavailable/redacted state. An explanatory next action references a gap/criterion/content basis rather than inventing an evidence quote.
- **NFR02-AC03** — A student can inspect why a result was produced, what was considered, uncertainty, and whether it is provisional/current/stale. Confirmed mapping, self-report, model suggestion and submitted artifact remain distinguishable.
- **NFR02-AC04** — Re-running AI is not claimed to reproduce identical prose. Preserve original outputs and request metadata sufficient to audit a result; never store hidden model reasoning as a requirement.

### Verification

Inspect release fixture outputs for complete references and labels, including stale/deleted records. User explanation comprehension is measured separately by NFR05.

### Basis and boundaries

[Baseline 1.0](../baseline-v1.md) sets pilot assumptions under the user's finalization request. [The research record](../../references/elicitation-2026-11-01.md) supports the product rationale, not these numeric thresholds. Targets can change only with a documented baseline revision, condition and rationale; do not silently loosen them after a failure.

### Relationships

[Acceptance catalog](../../research/acceptance-v1.md) · [rubric contract](../../domain/backend-rubric-v1.md) · [requirements overview](../overview.md) · [Vietnamese traceability](../../../report/requirement-traceability.md).
