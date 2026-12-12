---
type: "Quality Requirement"
title: "NFR08 Maintainable business contracts"
description: "Keep observable business meaning stable and make changes reproducible and traceable."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "RP06 measurement conditions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators and limits"}, {"id": "PROV", "resource": "https://www.w3.org/TR/prov-o/", "title": "W3C PROV-O section 3.1"}, {"id": "GOOGLE", "resource": "https://google.github.io/eng-practices/review/reviewer/looking-for.html", "title": "Google Engineering Practices, Design and Tests"}]
x-project-id: "NFR08"
x-requirement-state: "accepted"
x-specification-state: "approved-quality-baseline"
x-specification-revision: "RP06-approved-2026-12-12"
x-in-scope: true
---

# NFR08 Maintainable business contracts

RP06 quality baseline approved under [D25](../../decisions/d25.md); later evidence-based relaxation is permitted with recorded original/revised conditions and rationale. Applies to the complete agreed product, independently of implementation progress. [Historical text](../history/quality-records-before-rp06.json) is not current numeric acceptance authority.

## Need and traceability

Needs UN01–UN05 as applicable. Functional drivers: FR02/03/05/06/08/09/12/15. Rules: BR04/05/06/10/12/13/16. Verification group **VQ08**.

## Quality scenario

- Source/stimulus: A model configuration, catalog version or inference preparation method changes.
- Environment/artifact: The same approved ownership, lifecycle and rubric rules across controlled integrations.
- Expected response: Keep observable business meaning stable and make changes reproducible and traceable.
- Response measure: the acceptance conditions below, using the shared W1/W2/QE definitions.

## Acceptance conditions

- **NFR08-AC01** — Every published identifier, ownership check, support/currentness transition and applicable budget rule remains enforceable independently of generated prose; a substituted model response cannot invent a valid identity or bypass the business contract.

- **NFR08-AC02** — The same deterministic business-contract cases pass with a controlled inference substitute and the selected live integration; changing model configuration preserves owner/goal/evidence/action semantics. No second paid provider is required solely to demonstrate this property.

- **NFR08-AC03** — A reviewed new criterion/version and retirement can be introduced through the catalog contract without rewriting unrelated owner history; incompatible interpretations remain labelled and migration is explicit. Record the change impact and affected regression cases.

- **NFR08-AC04** — From a clean documented environment, another contributor can configure the implemented system, run its declared checks and locate FR/NFR→design→verification links using actual commands/configuration templates without sharing private secrets. Versions and migration/recovery instructions match what was implemented.

## Target rationale and evidence limits

Success is a concrete change/reproduction exercise, not a code-coverage percentage or number of microservices. Component/API/storage decisions remain later design; this requirement does not mandate a Feature Store, vector database or model registry.

Source locators: [RP06 evidence ledger](../../references/rp06-quality-evidence.md). Sources support methods/principles, not these project-specific numerical thresholds.

## Verification and unresolved design

VQ08: substitution and catalog-version change exercises with fixed business cases; inspect responsibility/traceability records and execute a clean-environment reproduction when implementation exists. No maintainability result is claimed now.

Detailed fixtures, deployment/provider limits and timing instrumentation follow RP09–RP15. Numerical targets are approved as specification, not measured results. Scope approval does not establish implementation, a completed study or a commercial SLA.
