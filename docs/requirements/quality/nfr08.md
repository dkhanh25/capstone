---
type: "Quality Requirement"
title: "NFR08 Maintainable business contracts"
description: "Maintainable business contracts."
tags: ["requirements"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:44:11Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","title":"Requirements baseline 1.0 and finalization authority","id":"B1"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"}]
x-project-id: "NFR08"
x-requirement-state: "proposed"
x-priority: "M"
x-baseline-version: "1.0"
x-specification-state: "baselined"
x-release-scope: "mvp"
---

# NFR08 Maintainable business contracts

## Baseline and need

Version 1.0; MVP release gate. Needs: UN01–UN05. The numbers below are selected engineering/evaluation targets, not measured results or externally mandated standards.

## Requirement and acceptance conditions

- **NFR08-AC01** — Role/catalog definitions, criterion references, ownership, state transitions and quota/currentness rules remain explicit contracts independent of generated prose. A provider response cannot invent a valid identifier or override those rules.
- **NFR08-AC02** — The same business contract checks pass with a deterministic analysis substitute and with the chosen live analysis integration; changing provider configuration must not require changing ownership, goal, evidence or activity semantics.
- **NFR08-AC03** — Catalog/rubric versions can be added and retired through FR15 without rewriting unrelated personal records. Version migration and non-equivalent comparison rules remain testable.
- **NFR08-AC04** — Document how to configure, run, back up and verify the implemented application using its actual source commands when source exists. No stack, service count, deployment topology or vector database is mandated by this requirement.

## Verification

Review responsibility boundaries and run provider-substitution plus catalog-version contract cases when implemented; until then verify the requirement/domain contracts only.

## Basis and boundaries

[Baseline 1.0](../baseline-v1.md) sets pilot assumptions under the user's finalization request. [The research record](../../references/elicitation-2026-11-01.md) supports the product rationale, not these numeric thresholds. Targets can change only with a documented baseline revision, condition and rationale; do not silently loosen them after a failure.

## Relationships

[Acceptance catalog](../../research/acceptance-v1.md) · [rubric contract](../../domain/backend-rubric-v1.md) · [requirements overview](../overview.md) · [Vietnamese traceability](../../../report/requirement-traceability.md).
