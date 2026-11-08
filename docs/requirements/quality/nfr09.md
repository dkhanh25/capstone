---
type: "Quality Requirement"
tags: ["requirements"]
status: "draft"
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","title":"Requirements baseline 1.0 and finalization authority","id":"B1"}]
x-project-id: "NFR09"
x-requirement-state: "proposed"
title: "NFR09 Grounded AI output quality"
description: "Grounded AI output quality."
generated: {"by":"codex/gpt-6","at":"2026-11-07T09:03:27.0888564Z"}
x-priority: "M"
x-baseline-version: "1.1"
x-specification-state: "baselined"
x-release-scope: "mvp"
---

# NFR09 Grounded AI output quality


## Prototype scope 1.1

Use a fixed labeled set separate from tuning, report criterion mapping precision/recall, evidence validity and insufficient-evidence errors; report actual sample size, limitations and unmeasured outcomes. No inherited numeric release threshold. See [baseline 1.1](../baseline-v1-1.md). The detail below is retained for 1.0 traceability and does not gate the prototype.

## Historical baseline 1.0 detail

### Baseline and need

Version 1.0; MVP release gate. Needs: UN02–UN04. The numbers below are selected engineering/evaluation targets, not measured results or externally mandated standards.

### Requirement and acceptance conditions

- **NFR09-AC01** — No successful persisted output may contain an unknown criterion ID, fabricated evidence excerpt or generated external learning URL outside the published reference catalog. All invalid-reference release fixtures are rejected or surfaced as failed/limited results.
- **NFR09-AC02** — On a held-out labeled set of at least 40 evidence units, with at least five positive and five negative opportunities for each of BE01–BE08, initial machine mapping has micro-precision at least 0.80 and micro-recall at least 0.70. Report empty outputs, false positives and false negatives; measure before student corrections.
- **NFR09-AC03** — Two independent project contributors annotate mappings and criterion support, record disagreements and adjudicate a reference set. Freeze the set before final evaluation; development examples are disjoint. Declare synthetic versus consented/anonymized student inputs and report performance separately when both exist.
- **NFR09-AC04** — For at least 20 held-out gap/next-action cases (which may reuse the same held-out evidence units), at least 16 satisfy all predefined checks: correct target, evidence-grounded rationale, explicit uncertainty where needed, feasible scoped action, and observable expected output. Record criterion-level failures, not just a global preference score.
- **NFR09-AC05** — No release evaluation case may falsely certify universal employability, equate missing evidence with zero ability, or promote a skill for inactivity/clicks/checklist completion alone. A failure blocks release until corrected and rerun on declared evaluation data; report any evaluation reuse and its limits.

### Verification

Publish annotation instructions, dataset composition, support/disagreement counts, TP/FP/FN and denominators, model/prompt/catalog versions and per-case judgments. No outside-expert review is claimed unless actually performed; the reference set measures alignment with this rubric, not true human proficiency.

### Basis and boundaries

[Baseline 1.0](../baseline-v1.md) sets pilot assumptions under the user's finalization request. [The research record](../../references/elicitation-2026-11-01.md) supports the product rationale, not these numeric thresholds. Targets can change only with a documented baseline revision, condition and rationale; do not silently loosen them after a failure.

### Relationships

[Acceptance catalog](../../research/acceptance-v1.md) · [rubric contract](../../domain/backend-rubric-v1.md) · [requirements overview](../overview.md) · [Vietnamese traceability](../../../report/requirement-traceability.md).
