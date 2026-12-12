---
type: "Quality Requirement"
title: "NFR06 Latency, capacity and operating cost"
description: "Respond within declared budgets, degrade explicitly and attribute resource usage without silent overspend."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "RP06 measurement conditions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators and limits"}, {"id": "SRE", "resource": "https://sre.google/sre-book/service-level-objectives/", "title": "Google SRE chapter 4, Service Level Objectives"}, {"id": "RETRY", "resource": "https://builder.aws.com/content/3EumjoZascWd1oZiEgL8ORlv3qE/timeouts-retries-and-backoff-with-jitter", "title": "AWS Builders Library, Timeouts, retries, and backoff with jitter"}]
x-project-id: "NFR06"
x-requirement-state: "accepted"
x-specification-state: "approved-quality-baseline"
x-specification-revision: "RP06-approved-2026-12-12"
x-in-scope: true
---

# NFR06 Latency, capacity and operating cost

RP06 quality baseline approved under [D25](../../decisions/d25.md); later evidence-based relaxation is permitted with recorded original/revised conditions and rationale. Applies to the complete agreed product, independently of implementation progress. [Historical text](../history/quality-records-before-rp06.json) is not current numeric acceptance authority.

## Need and traceability

Needs UN01–UN05 as applicable. Functional drivers: FR01–FR13/FR15/FR16. Rules: BR04/06/11/12/14. Verification group **VQ06**.

## Quality scenario

- Source/stimulus: Normal W1/W2 requests, a declared overload, or concurrent starts near a configured spending boundary.
- Environment/artifact: Reference profiles in the measurement contract, recorded deployment/network/model; no commercial population SLA.
- Expected response: Respond within declared budgets, degrade explicitly and attribute resource usage without silent overspend.
- Response measure: the acceptance conditions below, using the shared W1/W2/QE definitions.

## Acceptance conditions

- **NFR06-AC01** — Under W1, each ordinary read/write/control operation class has successful-response p95 end-to-end latency ≤2 seconds and ≥99% successful valid requests over the 30-minute measurement window. Report counts/errors per class; exclude deliberate negative fixtures and long export/inference completion, not accidental failures.

- **NFR06-AC02** — Under W2 with an operational provider, ≥90% of admitted runs complete with structurally valid usable results before the 120-second deadline; pending acknowledgement follows NFR03. Insufficient evidence can be a valid result, but blanket abstention cannot bypass NFR09 semantic evaluation. Report per-task counts, failure reasons and latency distributions.

- **NFR06-AC03** — Before admission, apply declared finite request/attempt/resource limits and configured per-run and period cost bounds using a versioned conservative price/usage estimate. Concurrent reservations cannot exceed the configured bound. Missing budget/pricing bounds disable paid starts, not manual work. Values are operator/deployment configuration, not student quotas or purchase authorization.

- **NFR06-AC04** — When rejected for size/load/budget, give an actionable limit/status without losing saved input or silently truncating evidence; disclose any accepted subset before analysis. Retries and waiting consume the same operation/deadline/cost envelope.

- **NFR06-AC05** — Record duration, logical operation identity, task/config/model, terminal reason, attempts, usage and cost/rate version when known, with estimates and unknowns labelled. Report inference, hosting and delivery costs separately; missing usage is not zero and local cancellation does not guarantee provider billing cancellation.

## Target rationale and evidence limits

W1/W2 are explicitly selected reference envelopes, not demand research or product caps. Two-second interaction latency and 120-second inference bounds make review practical; 99%/90% in-window completion targets stop fail-fast or always-fail implementations from appearing fast. Actual affordability depends on later provider selection and the team-approved budget, so no USD/month or per-user daily quota is invented.

Source locators: [RP06 evidence ledger](../../references/rp06-quality-evidence.md). Sources support methods/principles, not these project-specific numerical thresholds.

## Verification and unresolved design

VQ06: benchmark each operation class under W1; repeated live W2 when configuration is available; report environment/distributions/errors. Use deterministic accounting fixtures for exact-budget, parallel reservations, retry, unknown rate and overload boundaries. Live provider cost bounds must be justified before enabling paid requests.

Detailed fixtures, deployment/provider limits and timing instrumentation follow RP09–RP15. Numerical targets are approved as specification, not measured results. Scope approval does not establish implementation, a completed study or a commercial SLA.
