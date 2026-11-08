---
type: "Quality Requirement"
title: "NFR07 Export, deletion, backup and restore lifecycle"
description: "Export, deletion, backup and restore lifecycle."
tags: ["requirements"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-11-07T09:03:27.0687075Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","title":"Requirements baseline 1.0 and finalization authority","id":"B1"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"}]
x-project-id: "NFR07"
x-requirement-state: "proposed"
x-priority: "L"
x-baseline-version: "1.1"
x-specification-state: "baselined"
x-release-scope: "deferred"
---

# NFR07 Export, deletion, backup and restore lifecycle


## Prototype scope 1.1

Defer export, backup restore SLAs and production retention contracts. FR04/NFR01/NFR04 still govern removal, access and reuse in the prototype. See [baseline 1.1](../baseline-v1-1.md). The detail below is retained for 1.0 traceability and does not gate the prototype.

## Historical baseline 1.0 detail

### Baseline and need

Version 1.0; MVP release gate. Needs: UN02, UN05. The numbers below are selected engineering/evaluation targets, not measured results or externally mandated standards.

### Requirement and acceptance conditions

- **NFR07-AC01** — FR01 export contains the owner's retained records/history in UTF-8 JSON plus a readable text summary; export generation up to the pilot account limit finishes or visibly fails within 60 seconds. Credentials and other users are absent.
- **NFR07-AC02** — Delete immediately removes content from authorized app reads, new analysis and reminders. Within 24 hours purge source bodies, excerpts, content-bearing model outputs, feedback and derived indexes from active storage. Retain only non-content deletion markers, minimal IDs/times/version references needed to prevent resurrection.
- **NFR07-AC03** — On evidence deletion, remove/redact all content-bearing dependent snapshots, including mixed-input narratives that may quote or paraphrase it, and mark that history unavailable; preserve only independently unaffected snapshots. Account deletion applies to all owner data and cancels pending work.
- **NFR07-AC04** — Keep encrypted backups at most 30 days, with deletion markers applied before any restored service becomes available. Backups are not an alternative user-access path. Provider-side retention follows the disclosed terms from NFR01; do not claim immediate provider erasure if not supported.
- **NFR07-AC05** — Take recoverable backups at least daily (RPO at most 24 hours) and demonstrate restoration within four hours (RTO) for a declared pilot fixture dataset including two owners and at least 100 evidence revisions. Export artifacts are owner-protected and expire/purge within 24 hours.

### Verification

Test evidence/account deletion, mixed-source result redaction, export expiry, backup-age controls and one timed restore with deletion replay and cross-owner checks. RPO/RTO are chosen pilot targets, not production SLA promises.

### Basis and boundaries

[Baseline 1.0](../baseline-v1.md) sets pilot assumptions under the user's finalization request. [The research record](../../references/elicitation-2026-11-01.md) supports the product rationale, not these numeric thresholds. Targets can change only with a documented baseline revision, condition and rationale; do not silently loosen them after a failure.

### Relationships

[Acceptance catalog](../../research/acceptance-v1.md) · [rubric contract](../../domain/backend-rubric-v1.md) · [requirements overview](../overview.md) · [Vietnamese traceability](../../../report/requirement-traceability.md).
