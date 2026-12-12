---
type: "Quality Requirement"
title: "NFR02 Traceability and understandable results"
description: "Expose a complete input/method trail and a bounded, readable rationale without hidden chain-of-thought."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "RP06 measurement conditions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators and limits"}, {"id": "PROV", "resource": "https://www.w3.org/TR/prov-o/", "title": "W3C PROV-O section 3.1"}, {"id": "NIST", "resource": "https://tsapps.nist.gov/publication/get_pdf.cfm?pub_id=958388", "title": "NIST AI 600-1, sections 2.2, MEASURE 2.3/2.5, appendix A.1.4"}]
x-project-id: "NFR02"
x-requirement-state: "accepted"
x-specification-state: "approved-quality-baseline"
x-specification-revision: "RP06-approved-2026-12-12"
x-in-scope: true
---

# NFR02 Traceability and understandable results

RP06 quality baseline approved under [D25](../../decisions/d25.md); later evidence-based relaxation is permitted with recorded original/revised conditions and rationale. Applies to the complete agreed product, independently of implementation progress. [Historical text](../history/quality-records-before-rp06.json) is not current numeric acceptance authority.

## Need and traceability

Needs UN01–UN05 as applicable. Functional drivers: FR03/05/06/07/08/09/10/11/12/15. Rules: BR03/06/07/08/10/13. Verification group **VQ02**.

## Quality scenario

- Source/stimulus: An owner inspects or disputes a generated or manually corrected interpretation.
- Environment/artifact: Saved mappings, assessments, gaps and actions, including unavailable/deleted references.
- Expected response: Expose a complete input/method trail and a bounded, readable rationale without hidden chain-of-thought.
- Response measure: the acceptance conditions below, using the shared W1/W2/QE definitions.

## Acceptance conditions

- **NFR02-AC01** — Every persisted mapping/assessment/gap/action records owner, origin, creation time, goal/context revision, criterion/rubric version where applicable, input revision/segment references and method/configuration identity or manual-origin marker; every fixture record contains its applicable mandatory fields.

- **NFR02-AC02** — Each evidence-based claim resolves to the exact authorized supplied revision/segment and known criterion; an action references its gap/goal/criterion basis. Unavailable or redacted material is explicitly identified and never reconstructed as a quote.

- **NFR02-AC03** — The owner can inspect required-condition support, missing/counterevidence, provenance limits, currentness and rationale; distinguish model proposal, owner correction, self-report and reported outside opinion in text. Comprehension is measured under NFR05.

- **NFR02-AC04** — Retain permitted original output plus reproducibility metadata for audit, not a promise of identical stochastic prose; expose a concise justification, never require storing hidden model reasoning. Deletion overrides trace detail under NFR07.

## Target rationale and evidence limits

Complete mandatory references are necessary to make an interpretation reviewable; a valid locator does not prove semantic support or artifact authenticity. NFR09 evaluates the separate semantic question.

Source locators: [RP06 evidence ledger](../../references/rp06-quality-evidence.md). Sources support methods/principles, not these project-specific numerical thresholds.

## Verification and unresolved design

VQ02: audit every fixture result for applicable fields, resolvable authorized locators and readable provenance/currentness; include manual, mixed-source, redacted and unknown-reference cases. Auditability is not bitwise reproducibility.

Detailed fixtures, deployment/provider limits and timing instrumentation follow RP09–RP15. Numerical targets are approved as specification, not measured results. Scope approval does not establish implementation, a completed study or a commercial SLA.
