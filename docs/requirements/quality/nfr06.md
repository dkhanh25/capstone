---
type: "Quality Requirement"
title: "NFR06 Latency, capacity and operating cost"
description: "Latency, capacity and operating cost."
tags: ["requirements"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-11-07T09:03:27.0512902Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","title":"Requirements baseline 1.0 and finalization authority","id":"B1"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"}]
x-project-id: "NFR06"
x-requirement-state: "proposed"
x-priority: "M"
x-baseline-version: "1.1"
x-specification-state: "baselined"
x-release-scope: "mvp"
---

# NFR06 Latency, capacity and operating cost


## Prototype scope 1.1

Record elapsed time, failures and provider-reported token usage when available, with unknown values explicit; no monthly budget, concurrency SLA or fixed quotas as demo gates. See [baseline 1.1](../baseline-v1-1.md). The detail below is retained for 1.0 traceability and does not gate the prototype.

## Historical baseline 1.0 detail

### Baseline and need

Version 1.0; MVP release gate. Needs: UN02–UN05. The numbers below are selected engineering/evaluation targets, not measured results or externally mandated standards.

### Requirement and acceptance conditions

- **NFR06-AC01** — For 10 concurrent authenticated pilot sessions over a 10-minute run with at least 100 successful non-AI operations, ordinary saved-record reads/writes have p95 end-to-end latency at most two seconds. Use a documented test deployment, network and dataset of 100 live evidence items per account; exclude export, deletion processing and AI completion.
- **NFR06-AC02** — At most one AI operation per account is active at once and at most 20 AI operations may start per account in a rolling 24 hours. Reject excess starts clearly without losing input; request size and 90-second terminal deadline follow FR04/NFR03.
- **NFR06-AC03** — Set a pilot provider budget of USD 30 per calendar month and a USD 0.25 maximum reserved provider cost per user-triggered AI operation including both attempts. These are cost ceilings selected for this baseline, not authority to purchase services or claims about current provider prices.
- **NFR06-AC04** — Before sending, reserve a conservative worst-case cost using recorded model/rate version and bounded tokens/attempts; reject starts without remaining budget. Rate-limit retries inside the reservation. If a provider cannot enforce a reliable upper bound, disable that configuration rather than overspend.
- **NFR06-AC05** — Record duration, terminal status, token/usage quantities where available, retries, rate version, reservation and actual/estimated cost without evidence bodies. Report p50/p95, failures and cost separately; no missing measurement is treated as zero.

### Verification

Run load and quota/budget boundary fixtures, including parallel starts, two attempts and exhausted budget. Report hosting/email costs separately; their provider selection remains technical planning and does not loosen the AI ceiling.

### Basis and boundaries

[Baseline 1.0](../baseline-v1.md) sets pilot assumptions under the user's finalization request. [The research record](../../references/elicitation-2026-11-01.md) supports the product rationale, not these numeric thresholds. Targets can change only with a documented baseline revision, condition and rationale; do not silently loosen them after a failure.

### Relationships

[Acceptance catalog](../../research/acceptance-v1.md) · [rubric contract](../../domain/backend-rubric-v1.md) · [requirements overview](../overview.md) · [Vietnamese traceability](../../../report/requirement-traceability.md).
