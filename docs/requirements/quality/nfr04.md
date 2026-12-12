---
type: "Quality Requirement"
title: "NFR04 Currentness and historical consistency"
description: "Preserve history and invalidate affected interpretations before serving them as current."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "RP06 measurement conditions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators and limits"}, {"id": "PROV", "resource": "https://www.w3.org/TR/prov-o/", "title": "W3C PROV-O section 3.1"}, {"id": "NIST", "resource": "https://tsapps.nist.gov/publication/get_pdf.cfm?pub_id=958388", "title": "NIST AI 600-1, sections 2.2, MEASURE 2.3/2.5, appendix A.1.4"}]
x-project-id: "NFR04"
x-requirement-state: "accepted"
x-specification-state: "approved-quality-baseline"
x-specification-revision: "RP06-approved-2026-12-12"
x-in-scope: true
---

# NFR04 Currentness and historical consistency

RP06 quality baseline approved under [D25](../../decisions/d25.md); later evidence-based relaxation is permitted with recorded original/revised conditions and rationale. Applies to the complete agreed product, independently of implementation progress. [Historical text](../history/quality-records-before-rp06.json) is not current numeric acceptance authority.

## Need and traceability

Needs UN01–UN05 as applicable. Functional drivers: FR02/04/05/06/07/08/09/12/15/16. Rules: BR06/07/09/11/12/13. Verification group **VQ04**.

## Quality scenario

- Source/stimulus: Input, mapping, goal, criterion, method or context changes while previous results exist.
- Environment/artifact: Saved records, prepared/reused inference inputs, concurrent/late runs and restored history.
- Expected response: Preserve history and invalidate affected interpretations before serving them as current.
- Response measure: the acceptance conditions below, using the shared W1/W2/QE definitions.

## Acceptance conditions

- **NFR04-AC01** — After a successful change acknowledgement, the next successful current-result read cannot return a dependent old interpretation as current; revision checks also apply to prepared/reused inference context and newly completed runs.

- **NFR04-AC02** — A dependency matrix distinguishes evidence/mapping/criterion changes from availability-only planning context: changes affect only dependent artifacts; reducing available time alone changes plan feasibility, not unrelated evidence support.

- **NFR04-AC03** — Historical comparison identifies changed evidence/context/rubric/method and does not label reinterpretation, inactivity, clicks or action completion alone as skill growth or decline. Older output remains labelled with its original time and permitted references.

- **NFR04-AC04** — Across declared edit/delete/cancel/restore interleavings, zero stale promotions, lost acknowledged writes or resurrected deleted content are permitted; explicit reassessment can make a result current only against its still-valid pinned inputs.

## Target rationale and evidence limits

Consistency is measured at observable acknowledgement/read boundaries rather than mandating transactions, queues or caches. No timer-based skill decay is introduced; this is a data-validity requirement.

Source locators: [RP06 evidence ledger](../../references/rp06-quality-evidence.md). Sources support methods/principles, not these project-specific numerical thresholds.

## Verification and unresolved design

VQ04: enumerate change→affected/unaffected artifacts, then test reordered acknowledgements/completions and restore. Inspect revision identity, currentness and retained comparison explanation; no specific storage architecture is selected.

Detailed fixtures, deployment/provider limits and timing instrumentation follow RP09–RP15. Numerical targets are approved as specification, not measured results. Scope approval does not establish implementation, a completed study or a commercial SLA.
