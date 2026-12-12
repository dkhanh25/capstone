---
type: "Quality Requirement"
title: "NFR09 Grounded AI output quality"
description: "Validate references, quantify semantic alignment and action quality, and disclose uncertainty and coverage limits."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "RP06 measurement conditions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators and limits"}, {"id": "NIST", "resource": "https://tsapps.nist.gov/publication/get_pdf.cfm?pub_id=958388", "title": "NIST AI 600-1, sections 2.2, MEASURE 2.3/2.5, appendix A.1.4"}, {"id": "CHECKLIST", "resource": "https://doi.org/10.18653/v1/2020.acl-main.442", "title": "Ribeiro et al., Beyond Accuracy: Behavioral Testing of NLP Models with CheckList"}]
x-project-id: "NFR09"
x-requirement-state: "accepted"
x-specification-state: "approved-quality-baseline"
x-specification-revision: "RP06-approved-2026-12-12"
x-in-scope: true
---

# NFR09 Grounded AI output quality

RP06 quality baseline approved under [D25](../../decisions/d25.md); later evidence-based relaxation is permitted with recorded original/revised conditions and rationale. Applies to the complete agreed product, independently of implementation progress. [Historical text](../history/quality-records-before-rp06.json) is not current numeric acceptance authority.

## Need and traceability

Needs UN01–UN05 as applicable. Functional drivers: FR03/05/06/07/08/09/10/12/16. Rules: BR01/02/03/04/07/08/09/10/13/16. Verification group **VQ09**.

## Quality scenario

- Source/stimulus: An owner requests mapping, condition-level assessment or a next action from permitted supplied material.
- Environment/artifact: Reviewed criterion versions; frozen held-out evaluation separate from RP05 calibration/development; declared model/prompt/config.
- Expected response: Validate references, quantify semantic alignment and action quality, and disclose uncertainty and coverage limits.
- Response measure: the acceptance conditions below, using the shared W1/W2/QE definitions.

## Acceptance conditions

- **NFR09-AC01** — No accepted persisted output contains an unknown criterion/segment, fabricated exact excerpt or invented externally recommended resource URL outside the allowed source set. Reject or visibly limit invalid output; separately review whether a valid excerpt actually supports the claim.

- **NFR09-AC02** — On the QE reference set, initial uncorrected mapping has micro-precision ≥0.85 and micro-recall ≥0.70; publish TP/FP/FN, candidate-universe rules, per-criterion results and abstentions. A zero denominator is undefined, not a perfect score.

- **NFR09-AC03** — For QE condition-support cases, report the four-state confusion matrix and per-state counts; target macro-F1 ≥0.75 across supported/partial/insufficient/conflicting. Across declared critical fixtures, zero accepted claims may equate missing evidence with inability, certify universal employability, or promote skill from inactivity/clicks/completion alone.

- **NFR09-AC04** — At least 16 of 20 held-out planning/re-entry cases satisfy every predefined check: correct goal/criterion context, grounded rationale, explicit limitations, feasible scope given supplied constraints, and an observable next output. Show per-check failures and whether the appropriate next step is clarification rather than remedial practice.

- **NFR09-AC05** — Freeze criterion/annotation instructions and held-out data before final evaluation. Obtain independent condition/mapping judgements and document disagreement/adjudication, reviewer background and synthetic/authorized-real provenance; unstaffed review or inadequate QE coverage leaves the quality claim unverified. Owner correction is not the reference truth.

- **NFR09-AC06** — Evaluate before owner corrections and record model/prompt/catalog/method versions. After tuning on a failed held-out set, label subsequent scores as reused-set diagnostics and obtain fresh held-out cases for a new generalization claim; expose unsupported catalog scope and all unmeasured outcomes.

## Target rationale and evidence limits

Mapping precision is prioritized over recall because a false positive can create an unsupported assessment; recall prevents always-abstain behavior. Macro-F1 prevents majority-state accuracy from hiding missing/conflicting cases. 0.85/0.70/0.75 and 16/20 are project-selected exploratory acceptance targets, not validated industry thresholds. They assess alignment with a reviewed local rubric, never true proficiency or long-term growth.

Source locators: [RP06 evidence ledger](../../references/rp06-quality-evidence.md). Sources support methods/principles, not these project-specific numerical thresholds.

## Verification and unresolved design

VQ09: reference-validation negatives, scored frozen mapping/support cases, blind planning/re-entry judgements and critical misleading-claim fixtures. Report counts/denominators and uncertainty; no actual dataset, reviewers, model run or score is claimed by writing these targets.

Detailed fixtures, deployment/provider limits and timing instrumentation follow RP09–RP15. Numerical targets are approved as specification, not measured results. Scope approval does not establish implementation, a completed study or a commercial SLA.
