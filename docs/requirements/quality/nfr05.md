---
type: "Quality Requirement"
title: "NFR05 Usability and supported presentation"
description: "Allow core tasks and controls without avoidable barriers, and make uncertainty/action meaning understandable."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "RP06 measurement conditions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators and limits"}, {"id": "KEYBOARD", "resource": "https://www.w3.org/WAI/WCAG22/Understanding/keyboard", "title": "W3C Understanding WCAG 2.2, SC 2.1.1"}, {"id": "COLOR", "resource": "https://www.w3.org/WAI/WCAG22/Understanding/use-of-color", "title": "W3C Understanding WCAG 2.2, SC 1.4.1"}, {"id": "REFLOW", "resource": "https://www.w3.org/WAI/WCAG22/Understanding/reflow", "title": "W3C Understanding WCAG 2.2, SC 1.4.10"}, {"id": "UX", "resource": "https://www.nngroup.com/articles/usability-metrics/", "title": "Jakob Nielsen, Usability Metrics, How to Measure"}]
x-project-id: "NFR05"
x-requirement-state: "accepted"
x-specification-state: "approved-quality-baseline"
x-specification-revision: "RP06-approved-2026-12-12"
x-in-scope: true
---

# NFR05 Usability and supported presentation

RP06 quality baseline approved under [D25](../../decisions/d25.md); later evidence-based relaxation is permitted with recorded original/revised conditions and rationale. Applies to the complete agreed product, independently of implementation progress. [Historical text](../history/quality-records-before-rp06.json) is not current numeric acceptance authority.

## Need and traceability

Needs UN01–UN05 as applicable. Functional drivers: FR01–FR13/FR15/FR16. Rules: BR02/03/07/08/09/11/14/16. Verification group **VQ05**.

## Quality scenario

- Source/stimulus: A SWE learner enters evidence, reviews an uncertain result or resumes a plan after interruption; an operator maintains catalog content.
- Environment/artifact: Vietnamese interface; documented Chrome/Edge versions on desktop and mobile-width/reflow views; keyboard use.
- Expected response: Allow core tasks and controls without avoidable barriers, and make uncertainty/action meaning understandable.
- Response measure: the acceptance conditions below, using the shared W1/W2/QE definitions.

## Acceptance conditions

- **NFR05-AC01** — Core owner/operator controls are keyboard reachable/operable with visible focus and input labels; errors identify the field and preserve supplied input. Support/currentness/error states use text rather than color alone.

- **NFR05-AC02** — For documented browser versions, Vietnamese prose and primary actions remain usable at 1280 CSS-pixel desktop and 390/320 CSS-pixel widths; reflow does not require page-level two-dimensional scrolling. Code/diagram regions may scroll locally when the content genuinely needs two dimensions. This is a scoped target, not full WCAG conformance.

- **NFR05-AC03** — In a planned formative study of five consented SWE-goal users, at least four complete goal→evidence→mapping review→qualified result→saved next step without facilitator intervention within 15 minutes; actual AI waiting is included and disclosed. Participants and timings are not yet available.

- **NFR05-AC04** — At least four of the five correctly distinguish insufficient evidence from inability and action completion from skill proof using a predefined answer rubric; at least four resume a saved goal and confirm/change a feasible next step within 3 minutes without re-entering unchanged evidence.

## Target rationale and evidence limits

A five-person formative round is a feasibility choice, not a representative population estimate or source-mandated sample. Four successes expose recurring blockers; 15 minutes includes setup of a meaningful cycle, while 3 minutes focuses on re-entry. Accessibility criteria are a deliberate scoped subset, with 320 CSS pixels grounded in reflow guidance.

Source locators: [RP06 evidence ledger](../../references/rp06-quality-evidence.md). Sources support methods/principles, not these project-specific numerical thresholds.

## Verification and unresolved design

VQ05: keyboard/reflow/error-state inspection for owner and catalog controls; record browser/device/version and authorized task study with assistance, completion/time and answer scoring. Report individual failures and limits; do not recruit or claim consent/results in this document.

Detailed fixtures, deployment/provider limits and timing instrumentation follow RP09–RP15. Numerical targets are approved as specification, not measured results. Scope approval does not establish implementation, a completed study or a commercial SLA.
