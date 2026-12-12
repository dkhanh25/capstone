---
type: "Reference Policy"
title: "Academic citations, claim evidence and decision rationale"
description: "Separates internal provenance, external knowledge and project-authored decisions in the report."
tags: ["references", "report"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-06T09:34:16Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D15", "resource": "/docs/decisions/d15.md", "title": "RP00 audience, goal and personalization direction"}, {"id": "D14", "resource": "/docs/decisions/d14.md", "title": "User academic-reference correction"}]
---

# Academic citations, claim evidence and decision rationale

## Boundaries

- Keep kickoff/ideation/chat/source provenance in the internal knowledge base. Do not cite internal baselines, schedules, personal code or project-authored rubric files as scholarly authority in the report.
- External factual claims need an original paper, standard, book, official specification/documentation or otherwise attributable source supporting that exact claim. Community sources can motivate topics, with authorship/date/limits; do not turn a roadmap into a validated proficiency standard.
- A project choice is a choice: state the driver, alternatives, source-supported properties, trade-offs, selected option and consequences. No citation is needed to prove that the team itself made a choice; a citation does not prove the choice is optimal.
- Own observations/results belong to methods, tables/figures and limitations. Reproducibility artifacts may be described as deliverables where relevant, but personal code is not a literature reference.
- The user-supplied sample is an internal structure reference, not evidence for our architecture, business scope or outcomes. Do not import its bibliography without reading the underlying sources.

## Coverage requested for the report

Under [D15](../decisions/d15.md), seek at least one or two useful external references for each substantive topic/decision rationale. Do not pad administrative/original material with unrelated citations. The reference explains a relevant knowledge basis, not external approval of the team's choice. Missing sources remain a visible gap before finalizing the section.

## Claim ledger fields

For each intended external claim, record: claim ID/text; report section; source author/title/URL or DOI; source section/page/version; retrieval/read date; what it supports; what it does not establish; project interpretation; citation key; review status. Unknown fields remain unknown, not invented.

Current bibliography audit below uses existing retained source knowledge; it does not claim these external pages were re-fetched on 2026-12-06. Refresh at the relevant design milestone before time-sensitive comparisons.

| Key | Disposition | Valid use | Invalid extrapolation / next work |
| --- | --- | --- | --- |
| `baseline` | Removed from report bibliography/citations | Internal coordination only | Cannot establish academic validity of our scope or acceptance |
| `backend-rubric` | Removed from report bibliography/citations | A project-authored design to explain and evaluate directly | Cannot validate its own level labels; RP05 needs sourced observable tasks and explicit adaptation rationale |
| `roadmap` | Retained with limited claim | A topic-navigation reference | Does not demonstrate local student pain, missing competitor features or a universal job standard; RP02 must compare actual tasks |
| `spring-rest` | Retained with limited claim | Example HTTP endpoint/JSON task | Does not endorse all API target conditions or an internship proficiency level |
| `fso-testing` | Retained with limited claim | A concrete backend integration-testing example | Does not itself validate our assessment of a person |
| `feast-inference` | Retained with limited claim | Serving/feature pattern as design inspiration | Does not prove the application needs Feast, that a projection is a complete Feature Store, or that reuse improves end-to-end latency |

## Decision record minimum

Problem and relevant FR/NFR → meaningful alternatives → externally supported properties and locally stated assumptions → trade-offs → proposed/accepted choice → consequences → validation/revisit condition. Record actual acceptance only when it occurs. Use ADRs for the team, and explain their substance in the report without citing the private ADR as an academic source.
