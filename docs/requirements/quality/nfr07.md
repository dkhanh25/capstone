---
type: "Quality Requirement"
title: "NFR07 Export, deletion, backup and restore lifecycle"
description: "Provide complete permitted exports, stop exposure on deletion and recover without resurrecting removed content."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "RP06 measurement conditions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators and limits"}, {"id": "LOG", "resource": "https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html", "title": "OWASP Logging Cheat Sheet, Data to exclude"}, {"id": "PROV", "resource": "https://www.w3.org/TR/prov-o/", "title": "W3C PROV-O section 3.1"}, {"id": "RECOVERY", "resource": "https://docs.aws.amazon.com/wellarchitected/latest/reliability-pillar/rel_planning_for_recovery_objective_defined_recovery.html", "title": "AWS Reliability Pillar, REL13-BP01"}]
x-project-id: "NFR07"
x-requirement-state: "accepted"
x-specification-state: "approved-quality-baseline"
x-specification-revision: "RP06-approved-2026-12-12"
x-in-scope: true
---

# NFR07 Export, deletion, backup and restore lifecycle

RP06 quality baseline approved under [D25](../../decisions/d25.md); later evidence-based relaxation is permitted with recorded original/revised conditions and rationale. Applies to the complete agreed product, independently of implementation progress. [Historical text](../history/quality-records-before-rp06.json) is not current numeric acceptance authority.

## Need and traceability

Needs UN01–UN05 as applicable. Functional drivers: FR01/04/06/09/11/12/13/16. Rules: BR06/12/14/15. Verification group **VQ07**.

## Quality scenario

- Source/stimulus: An owner exports/deletes content/account or the service restores a backup after a declared incident.
- Environment/artifact: Active and derived storage, protected export artifacts, backups, pending model/delivery jobs and provider boundary.
- Expected response: Provide complete permitted exports, stop exposure on deletion and recover without resurrecting removed content.
- Response measure: the acceptance conditions below, using the shared W1/W2/QE definitions.

## Acceptance conditions

- **NFR07-AC01** — For a W1-size account snapshot, a valid authorized export completes within 120 seconds in normal operation and includes retained owner records, permitted history, provenance and a documented machine-readable schema plus readable summary. Exclude credentials/other owners; protect download and expire server export artifacts within 24 hours.

- **NFR07-AC02** — On acknowledged evidence/account deletion, the next successful application read/analysis/reminder handoff cannot access the removed content. Purge content-bearing source, derived inputs/results, snippets and export artifacts from active storage within 24 hours; account deletion stops pending owner work.

- **NFR07-AC03** — Redact every dependent narrative that quotes or paraphrases removed evidence, including mixed-input history; retain only unaffected authorized material and minimal non-content deletion/audit markers. Never reconstruct missing content from old model output or cached inputs.

- **NFR07-AC04** — Keep protected backups for no more than 7 days; deletion markers must outlive any recoverable backup they govern and be applied before restored service reopens. Provider-side retention/erasure is disclosed separately under NFR01; the application does not promise unsupported provider erasure.

- **NFR07-AC05** — For the declared reference dataset and restore procedure, target RPO ≤24 hours and RTO ≤4 hours from the declared service interruption to authorized restored service. Demonstrate a timed restore including deletion replay, owner isolation and currentness checks; report actual timings/data loss and unavailable backup incidents.

## Target rationale and evidence limits

These are proposed operational trade-offs: bound active deletion processing and export exposure to one day, retain a short seven-day recovery horizon, tolerate at most one day of disaster data loss and a half-day recovery interruption for reflective planning. They are not legal deadlines or suitable guarantees for critical transaction systems. Values require review against the eventual hosting/backup capabilities; RPO/RTO are not availability percentages.

Source locators: [RP06 evidence ledger](../../references/rp06-quality-evidence.md). Sources support methods/principles, not these project-specific numerical thresholds.

## Verification and unresolved design

VQ07: complete export and owner-only download; deletion races, mixed narratives and derived reuse; clocked purge/expiry; age-bound backup and timed restore with deletion replay. This document specifies a drill, not a completed backup/restore result.

Detailed fixtures, deployment/provider limits and timing instrumentation follow RP09–RP15. Numerical targets are approved as specification, not measured results. Scope approval does not establish implementation, a completed study or a commercial SLA.
