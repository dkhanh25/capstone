---
type: "Quality Requirement"
title: "NFR03 Failure recovery and bounded analysis"
description: "Preserve committed input, show truthful terminal states and keep non-AI work usable; bound pending work."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "RP06 measurement conditions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators and limits"}, {"id": "SRE", "resource": "https://sre.google/sre-book/service-level-objectives/", "title": "Google SRE chapter 4, Service Level Objectives"}, {"id": "RETRY", "resource": "https://builder.aws.com/content/3EumjoZascWd1oZiEgL8ORlv3qE/timeouts-retries-and-backoff-with-jitter", "title": "AWS Builders Library, Timeouts, retries, and backoff with jitter"}]
x-project-id: "NFR03"
x-requirement-state: "accepted"
x-specification-state: "approved-quality-baseline"
x-specification-revision: "RP06-approved-2026-12-12"
x-in-scope: true
---

# NFR03 Failure recovery and bounded analysis

RP06 quality baseline approved under [D25](../../decisions/d25.md); later evidence-based relaxation is permitted with recorded original/revised conditions and rationale. Applies to the complete agreed product, independently of implementation progress. [Historical text](../history/quality-records-before-rp06.json) is not current numeric acceptance authority.

## Need and traceability

Needs UN01–UN05 as applicable. Functional drivers: FR01/04/05/06/08/09/13/16. Rules: BR04/06/11/12/14. Verification group **VQ03**.

## Quality scenario

- Source/stimulus: The model/delivery service times out, rejects, returns malformed data, or a request is duplicated/cancelled.
- Environment/artifact: Normal W1/W2 and declared injected dependency faults; saved-data service itself remains available.
- Expected response: Preserve committed input, show truthful terminal states and keep non-AI work usable; bound pending work.
- Response measure: the acceptance conditions below, using the shared W1/W2/QE definitions.

## Acceptance conditions

- **NFR03-AC01** — During an isolated model outage, owner browsing/editing, manual plans/reviews and reminder controls remain usable at W1 targets; export remains available under the NFR07 lifecycle targets; no committed input/prior result is lost or shown as successful new analysis.

- **NFR03-AC02** — At W2, accepted analysis acknowledges pending within 2 seconds and reaches a visible succeeded, failed, timed-out or cancelled state within 120 seconds from submission, including admission, waiting, validation and retries; late work cannot become current after the deadline.

- **NFR03-AC03** — Repeated submissions for one logical operation cannot create duplicate committed results; retries stay within the same deadline and configured attempt/cost bounds. After terminal failure, the owner can retry explicitly; a new logical request has a distinct identity.

- **NFR03-AC04** — Cancellation, edit, deletion or lost authorization prevents late output from overwriting newer/current data or revealing removed content; retain only permitted failure/audit metadata.

- **NFR03-AC05** — For operational scheduling under W1, due in-app checkpoints are correct on the next successful read; opted-in email is handed off to the delivery provider within 5 minutes of due time. Recheck consent/current schedule before handoff. Record failed/unknown delivery and do not promise inbox arrival or create a catch-up task debt after outage.

## Target rationale and evidence limits

Two seconds is a proposed acknowledgement budget matching ordinary interactions; 120 seconds bounds one review interruption including external inference. Five minutes is a proposed review-reminder tolerance, not emergency delivery. These are new project targets, not inherited service SLAs. Retry count is chosen in design but must be finite and share the deadline.

Source locators: [RP06 evidence ledger](../../references/rp06-quality-evidence.md). Sources support methods/principles, not these project-specific numerical thresholds.

## Verification and unresolved design

VQ03: deterministic timeout/network/invalid-output faults; model outage plus W1 actions; duplicate/cancel/edit/delete/late races; virtual-clock timezone, opt-out-before-handoff, delivery rejection/unknown and outage-resume cases. Normal useful-completion rate is separately constrained by NFR06.

Detailed fixtures, deployment/provider limits and timing instrumentation follow RP09–RP15. Numerical targets are approved as specification, not measured results. Scope approval does not establish implementation, a completed study or a commercial SLA.
