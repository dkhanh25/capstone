---
type: "Quality Requirement"
title: "NFR01 Privacy and access isolation"
description: "Privacy and access isolation."
tags: ["requirements"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-11-07T09:03:26.9988474Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","title":"Requirements baseline 1.0 and finalization authority","id":"B1"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"}]
x-project-id: "NFR01"
x-requirement-state: "proposed"
x-priority: "M"
x-baseline-version: "1.1"
x-specification-state: "baselined"
x-release-scope: "mvp"
---

# NFR01 Privacy and access isolation


## Prototype scope 1.1

Authorize reads, writes and reuse by owner; no raw evidence in operational logs; use synthetic or appropriately authorized data for provider/evaluation. See [baseline 1.1](../baseline-v1-1.md). The detail below is retained for 1.0 traceability and does not gate the prototype.

## Historical baseline 1.0 detail

### Baseline and need

Version 1.0; MVP release gate. Needs: UN02–UN05. The numbers below are selected engineering/evaluation targets, not measured results or externally mandated standards.

### Requirement and acceptance conditions

- **NFR01-AC01** — All protected reads/writes, exports, analysis results, reminders and operator actions enforce owner/role checks. Across the release access-control matrix, zero successful cross-owner or anonymous protected accesses are permitted.
- **NFR01-AC02** — Before first AI use, disclose the data categories sent and require the student's explicit analysis action. Submit only selected revisions and relevant catalog context. Evidence text cannot instruct the system to change permissions, fetch URLs or access another account.
- **NFR01-AC03** — Production data is encrypted in transit; credentials/provider secrets and evidence bodies are excluded from ordinary application logs and reminder emails. Storage/backups use access controls and encryption at rest; credentials are not stored in reversible plaintext.
- **NFR01-AC04** — Document provider retention/training and deletion terms before real student input is enabled. If provider settings/terms cannot meet the disclosed boundary, allow only synthetic evaluation data until resolved. An upload/link never grants source account access.

### Verification

Run two-owner and anonymous negative checks for every private operation, role-restricted catalog publication, prompt-injection fixtures, log/email inspection and configuration review. Test expiry/sign-out and deletion cancellation.

### Basis and boundaries

[Baseline 1.0](../baseline-v1.md) sets pilot assumptions under the user's finalization request. [The research record](../../references/elicitation-2026-11-01.md) supports the product rationale, not these numeric thresholds. Targets can change only with a documented baseline revision, condition and rationale; do not silently loosen them after a failure.

### Relationships

[Acceptance catalog](../../research/acceptance-v1.md) · [rubric contract](../../domain/backend-rubric-v1.md) · [requirements overview](../overview.md) · [Vietnamese traceability](../../../report/requirement-traceability.md).
