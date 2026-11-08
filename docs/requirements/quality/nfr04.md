---
type: "Quality Requirement"
title: "NFR04 Currentness and historical consistency"
description: "Currentness and historical consistency."
tags: ["requirements"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-11-07T09:03:27.0295400Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","title":"Requirements baseline 1.0 and finalization authority","id":"B1"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"}]
x-project-id: "NFR04"
x-requirement-state: "proposed"
x-priority: "M"
x-baseline-version: "1.1"
x-specification-state: "baselined"
x-release-scope: "mvp"
---

# NFR04 Currentness and historical consistency


## Prototype scope 1.1

A new or removed revision cannot silently reuse prior derived context or display its analysis as current. A late response cannot overwrite a newer active revision. See [baseline 1.1](../baseline-v1-1.md). The detail below is retained for 1.0 traceability and does not gate the prototype.

## Historical baseline 1.0 detail

### Baseline and need

Version 1.0; MVP release gate. Needs: UN03–UN05. The numbers below are selected engineering/evaluation targets, not measured results or externally mandated standards.

### Requirement and acceptance conditions

- **NFR04-AC01** — Saving evidence/mapping changes or target migration invalidates dependent current mappings/assessments/gaps/plan references before the next successful current-result read. Deleting input immediately makes related content unavailable under NFR07.
- **NFR04-AC02** — For a current result, the referenced input and goal versions exactly match its declared analysis scope. An old result remains accessible only with a stale/historical label and permitted references.
- **NFR04-AC03** — Only explicit reassessment/migration promotes a new current interpretation. New method/rubric interpretations are not presented as student improvement; comparison notices identify changed conditions.
- **NFR04-AC04** — Saved snapshots retain original attribution and versions except explicit redaction/deletion. Restoration also reapplies deletion markers and does not make a formerly deleted/retired version newly current.

### Verification

Use fixtures for edit, correction/rejection, goal-focus change, catalog migration, delete, delayed analysis and restore. All declared dependencies must invalidate; no stale result may pass as current.

### Basis and boundaries

[Baseline 1.0](../baseline-v1.md) sets pilot assumptions under the user's finalization request. [The research record](../../references/elicitation-2026-11-01.md) supports the product rationale, not these numeric thresholds. Targets can change only with a documented baseline revision, condition and rationale; do not silently loosen them after a failure.

### Relationships

[Acceptance catalog](../../research/acceptance-v1.md) · [rubric contract](../../domain/backend-rubric-v1.md) · [requirements overview](../overview.md) · [Vietnamese traceability](../../../report/requirement-traceability.md).
