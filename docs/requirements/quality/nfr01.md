---
type: "Quality Requirement"
title: "NFR01 Privacy and access isolation"
description: "Enforce ownership/permission independently of model text, minimize disclosed content and prevent secret leakage."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "RP06 measurement conditions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source locators and limits"}, {"id": "AUTH", "resource": "https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html", "title": "OWASP Authorization Cheat Sheet"}, {"id": "LOG", "resource": "https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html", "title": "OWASP Logging Cheat Sheet, Data to exclude"}, {"id": "INJECT", "resource": "https://genai.owasp.org/llmrisk/llm01-prompt-injection/", "title": "OWASP LLM01:2025 Prompt Injection"}]
x-project-id: "NFR01"
x-requirement-state: "accepted"
x-specification-state: "approved-quality-baseline"
x-specification-revision: "RP06-approved-2026-12-12"
x-in-scope: true
---

# NFR01 Privacy and access isolation

RP06 quality baseline approved under [D25](../../decisions/d25.md); later evidence-based relaxation is permitted with recorded original/revised conditions and rationale. Applies to the complete agreed product, independently of implementation progress. [Historical text](../history/quality-records-before-rp06.json) is not current numeric acceptance authority.

## Need and traceability

Needs UN01–UN05 as applicable. Functional drivers: FR01/04/05/06/11/12/13/15. Rules: BR03/04/06/14/15. Verification group **VQ01**.

## Quality scenario

- Source/stimulus: An owner, anonymous client, catalog operator or hostile evidence requests protected data or an operation.
- Environment/artifact: All private reads, writes, exports, derived/reused context, recovery links and provider/delivery boundaries.
- Expected response: Enforce ownership/permission independently of model text, minimize disclosed content and prevent secret leakage.
- Response measure: the acceptance conditions below, using the shared W1/W2/QE definitions.

## Acceptance conditions

- **NFR01-AC01** — Across the enumerated anonymous/two-owner/catalog-operator matrix, zero unauthorized successful reads, writes, inference reuse, exports or catalog publication are permitted; expired or revoked access cannot regain protected content.

- **NFR01-AC02** — Before transmitting personal evidence to a model service, disclose categories and the selected provider/configuration retention boundary; require the owner-triggered analysis action and send only selected permitted revisions/context. Evidence instructions cannot grant permissions, fetch URLs or execute code.

- **NFR01-AC03** — Use encrypted transport for authenticated application/provider traffic and protected encryption/access for stored personal data/backups; no plaintext or reversibly stored passwords or client-visible provider secrets. Inspect configuration and representative traffic/storage rather than claim certification.

- **NFR01-AC04** — Operational logs, error payloads and reminder email bodies contain no evidence text, generated personal narratives, credentials or tokens; protected persisted interpretation records remain subject to owner access and deletion. Record only required diagnostic identifiers/status/usage in ordinary logs.

- **NFR01-AC05** — Record actual provider retention/training and deletion settings/terms before enabling real personal evidence for that configuration; if the declared boundary cannot be met, block personal-data transmission while allowing synthetic evaluation and manual workflows.

## Target rationale and evidence limits

Zero unauthorized successes is a domain invariant for the defined matrix, not proof that every possible attack is impossible. Provider documentation/settings are a deployment dependency, not an invented legal-compliance conclusion.

Source locators: [RP06 evidence ledger](../../references/rp06-quality-evidence.md). Sources support methods/principles, not these project-specific numerical thresholds.

## Verification and unresolved design

VQ01: enumerate protected operations and actors; tamper identifiers, expired/revoked links, direct derived-data access and injection instructions; inspect transport/storage settings, logs, emails and provider-boundary disclosure. No penetration test has been run.

Detailed fixtures, deployment/provider limits and timing instrumentation follow RP09–RP15. Numerical targets are approved as specification, not measured results. Scope approval does not establish implementation, a completed study or a commercial SLA.
