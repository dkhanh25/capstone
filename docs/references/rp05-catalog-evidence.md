---
type: "Source Evidence"
title: "RP05 catalog and rubric evidence"
description: "Inspected source locators, supported facts and local adaptation boundaries."
tags: ["requirements", "RP05"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:08:31Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "SWEBOK", "resource": "https://ieeecs-media.computer.org/media/education/swebok/swebok-v4.pdf", "title": "IEEE Computer Society, SWEBOK Guide v4.0a"}, {"id": "NASA", "resource": "https://www.nasa.gov/reference/appendix-c-how-to-write-a-good-requirement/", "title": "NASA, Appendix C: How to Write a Good Requirement"}, {"id": "GOOGLE", "resource": "https://google.github.io/eng-practices/review/reviewer/looking-for.html", "title": "Google Engineering Practices: What to look for in a code review"}, {"id": "PYTEST", "resource": "https://docs.pytest.org/en/stable/how-to/parametrize.html", "title": "pytest: How to parametrize fixtures and test functions"}, {"id": "OWASP", "resource": "https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html", "title": "OWASP Authorization Cheat Sheet"}, {"id": "PG", "resource": "https://www.postgresql.org/docs/19/transaction-iso.html", "title": "PostgreSQL 19: Transaction Isolation"}, {"id": "MIT", "resource": "https://missing.csail.mit.edu/2026/version-control/", "title": "MIT Missing Semester 2026: Version Control"}, {"id": "OTEL", "resource": "https://opentelemetry.io/docs/concepts/signals/traces/", "title": "OpenTelemetry: Traces"}, {"id": "PROV", "resource": "https://www.w3.org/TR/prov-o/", "title": "W3C PROV-O section 3.1"}]
---

# RP05 catalog and rubric evidence

Accessed 2026-12-12. Sources below were inspected for the stated passages, not validated in their entirety. Source facts and local decisions are separate. Public availability does not mean unrestricted copying. Current records contain original criteria and links, not a reproduced course or standard.

| Source | Inspected locator / bounded fact | Local use and limit |
| --- | --- | --- |
| SWEBOK | PDF identifies v4.0a; Introduction and knowledge-area overview describe 18 areas of generally accepted SWE knowledge. | Coverage orientation; eight starter groups are our selection, not the complete SWEBOK taxonomy or its proficiency levels. Official web landing did not open reliably; PDF was accessible. The URL is mutable; retain observed version in content records. |
| NASA | Appendix C, C.2–C.4: requirement clarity, verification and rationale/traceability guidance. | REQ candidate tasks; not a student grading scale. |
| GOOGLE | What to look for in a code review: Design, Functionality, Complexity, Tests. | Design/implementation/test-detection examples; not a complete CS curriculum or personal capability certification. |
| PYTEST | How to parametrize fixtures and test functions; example input/expected-output arguments. | Test case concreteness; illustrative framework only, no stack commitment or source-defined D2. |
| OWASP | Least privilege, deny by default, validate permissions on every request. | Authorization examples; does not prove the platform or learner is secure. |
| PG | Version 19, section 13.2 Transaction Isolation: anomaly definitions and isolation behavior. | Explicit interleavings/concurrency trade-offs; not a database selection or general proficiency standard. |
| MIT | 2026 Version Control: introductory motivations, snapshots/history metadata and collaboration. | Change provenance/contribution; proposed conflict-resolution task is local extension, not a course-certified level. |
| OTEL | Traces conceptual introduction: a trace represents a request's path through an application. | Request-path troubleshooting examples; instrumentation-choice task is a local extension, not a proven ranking. |
| PROV | Section 3.1, entity/activity/agent and derivation relations. | Pin inputs/outputs and revisions for traceability, without requiring RDF or proving authenticity. |

## Decisions requiring project review rather than a citation alone

D1–D3 are **local task-depth tags**, not copied from a standard. Four support states follow the accepted RP03 vocabulary and are operationalized here; these thresholds are not empirical findings. The worked criterion and synthetic expectations require content review and future evaluation. No level of user ability is inferred solely from source prestige.

License/reuse status: links and original short paraphrases only at present. No blanket permission asserted for bulk ingestion, redistribution, translated copies or future RAG corpora; inspect the relevant source terms before those uses. Content reviewer/owner remains unassigned. Sources are not an academic citation for internal scope approval; D21 records that separately.

## Source links

- **SWEBOK** — [IEEE Computer Society, SWEBOK Guide v4.0a](https://ieeecs-media.computer.org/media/education/swebok/swebok-v4.pdf).
- **NASA** — [NASA, Appendix C: How to Write a Good Requirement](https://www.nasa.gov/reference/appendix-c-how-to-write-a-good-requirement/).
- **GOOGLE** — [Google Engineering Practices: What to look for in a code review](https://google.github.io/eng-practices/review/reviewer/looking-for.html).
- **PYTEST** — [pytest: How to parametrize fixtures and test functions](https://docs.pytest.org/en/stable/how-to/parametrize.html).
- **OWASP** — [OWASP Authorization Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html).
- **PG** — [PostgreSQL 19: Transaction Isolation](https://www.postgresql.org/docs/19/transaction-iso.html).
- **MIT** — [MIT Missing Semester 2026: Version Control](https://missing.csail.mit.edu/2026/version-control/).
- **OTEL** — [OpenTelemetry: Traces](https://opentelemetry.io/docs/concepts/signals/traces/).
- **PROV** — [W3C PROV-O section 3.1](https://www.w3.org/TR/prov-o/).
