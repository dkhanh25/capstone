---
type: "Source Evidence"
title: "RP06 quality evidence and local target rationale"
description: "Inspected source facts separated from project-selected thresholds."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:19:41Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "AUTH", "resource": "https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html", "title": "OWASP Authorization Cheat Sheet"}, {"id": "LOG", "resource": "https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html", "title": "OWASP Logging Cheat Sheet, Data to exclude"}, {"id": "INJECT", "resource": "https://genai.owasp.org/llmrisk/llm01-prompt-injection/", "title": "OWASP LLM01:2025 Prompt Injection"}, {"id": "PROV", "resource": "https://www.w3.org/TR/prov-o/", "title": "W3C PROV-O section 3.1"}, {"id": "SRE", "resource": "https://sre.google/sre-book/service-level-objectives/", "title": "Google SRE chapter 4, Service Level Objectives"}, {"id": "RETRY", "resource": "https://builder.aws.com/content/3EumjoZascWd1oZiEgL8ORlv3qE/timeouts-retries-and-backoff-with-jitter", "title": "AWS Builders Library, Timeouts, retries, and backoff with jitter"}, {"id": "KEYBOARD", "resource": "https://www.w3.org/WAI/WCAG22/Understanding/keyboard", "title": "W3C Understanding WCAG 2.2, SC 2.1.1"}, {"id": "COLOR", "resource": "https://www.w3.org/WAI/WCAG22/Understanding/use-of-color", "title": "W3C Understanding WCAG 2.2, SC 1.4.1"}, {"id": "REFLOW", "resource": "https://www.w3.org/WAI/WCAG22/Understanding/reflow", "title": "W3C Understanding WCAG 2.2, SC 1.4.10"}, {"id": "UX", "resource": "https://www.nngroup.com/articles/usability-metrics/", "title": "Jakob Nielsen, Usability Metrics, How to Measure"}, {"id": "RECOVERY", "resource": "https://docs.aws.amazon.com/wellarchitected/latest/reliability-pillar/rel_planning_for_recovery_objective_defined_recovery.html", "title": "AWS Reliability Pillar, REL13-BP01"}, {"id": "NIST", "resource": "https://tsapps.nist.gov/publication/get_pdf.cfm?pub_id=958388", "title": "NIST AI 600-1, sections 2.2, MEASURE 2.3/2.5, appendix A.1.4"}, {"id": "GOOGLE", "resource": "https://google.github.io/eng-practices/review/reviewer/looking-for.html", "title": "Google Engineering Practices, Design and Tests"}, {"id": "CHECKLIST", "resource": "https://doi.org/10.18653/v1/2020.acl-main.442", "title": "Ribeiro et al., Beyond Accuracy: Behavioral Testing of NLP Models with CheckList"}]
---

# RP06 quality evidence and local target rationale

Accessed 2026-12-12. External content supplies principles and measurement methods; **none prescribes this project's workload, deadlines, cost cap, sample size or AI score cutoffs**. Exact selected numbers are proposals with local rationale in the measurement contract. No source claims current app compliance.

| ID | Inspected locator and bounded source fact | Application and limits |
| --- | --- | --- |
| AUTH | OWASP Authorization: least privilege, deny by default, permissions on every request and negative tests. | NFR01 actor/resource matrix; finite tests do not prove absolute security. |
| LOG | OWASP Logging: Data to exclude; avoid directly logging secrets/tokens/sensitive content and protect diagnostic data. | NFR01/NFR07 content minimization; product retention windows are local, not legal advice. |
| INJECT | OWASP LLM01:2025 introduction and direct/indirect injection. | Treat evidence as data and prevent model text granting application authority. A prompt or RAG alone is not full protection; no immunity claimed. |
| PROV | W3C PROV-O 3.1 entity/activity/agent and derivation vocabulary. | NFR02/04/07/08 versioned audit trails and changes; no RDF requirement or authenticity proof. Reuses the previously inspected RP03–RP05 passages. |
| SRE | Google SRE ch.4, Indicators/Objectives, Aggregation, Standardize Indicators: identify measurement scope, distributions and objectives separately from agreements. | NFR03/06 workload/percentiles/error denominators; does not endorse 2s, 120s, 99% or 90%. |
| RETRY | AWS Timeouts, retries, and backoff with jitter: Failures Happen; timeout, retry load/side effects and idempotency. Original AWS URL redirected to Builder Center. | NFR03/06 bounded operation and duplicate behavior; does not require AWS, a worker or a retry count. |
| KEYBOARD | W3C Understanding WCAG 2.2 SC 2.1.1. | Scoped keyboard-operation checks, not full WCAG certification. |
| COLOR | W3C Understanding WCAG 2.2 SC 1.4.1. | Text plus color for states; not an inference-quality guarantee. |
| REFLOW | W3C Understanding WCAG 2.2 SC 1.4.10, 320 CSS pixel discussion and genuinely two-dimensional content exceptions. | Responsive task views/local code-region scrolling; browser test widths are explicit, not a native-mobile app commitment. Understanding documents are informative explanations. |
| UX | Jakob Nielsen, Usability Metrics (2001), How to Measure: task success, time, errors and satisfaction. | NFR05 observed task/comprehension protocol; five participants, four successes, 15/3 minutes are local formative choices, not source-mandated values. |
| RECOVERY | AWS REL13-BP01 introduction/implementation guidance: define RTO/RPO based on impact and avoid arbitrary or unrealistic objectives. | NFR07 makes disaster tolerances explicit for review; 24h/4h/7d are local choices and must be checked against actual hosting. No AWS selection. |
| NIST | AI 600-1 (2024), 2.2 Confabulation; MS-2.3-002 and MS-2.5-001/003; A.1.4 pre-deployment testing limitations. PDF inspected; printed/PDF page numbers differ. | NFR02/04/09 motivates empirical/contextual evaluation and source checks; not an accuracy certificate or mandated benchmark/sample size. |
| GOOGLE | Google Engineering Practices, Design and Tests, previously inspected at RP05. | NFR08 change/reproduction exercises; no prescribed architecture or coverage %. |
| CHECKLIST | Ribeiro et al. (2020), behavioral testing framework previously inspected at RP02. | NFR09 targeted positive/negative/critical cases; no claim CheckList validates our rubric or employment readiness. |

## Source links

- **AUTH** — [OWASP Authorization Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html).
- **LOG** — [OWASP Logging Cheat Sheet, Data to exclude](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html).
- **INJECT** — [OWASP LLM01:2025 Prompt Injection](https://genai.owasp.org/llmrisk/llm01-prompt-injection/).
- **PROV** — [W3C PROV-O section 3.1](https://www.w3.org/TR/prov-o/).
- **SRE** — [Google SRE chapter 4, Service Level Objectives](https://sre.google/sre-book/service-level-objectives/).
- **RETRY** — [AWS Builders Library, Timeouts, retries, and backoff with jitter](https://builder.aws.com/content/3EumjoZascWd1oZiEgL8ORlv3qE/timeouts-retries-and-backoff-with-jitter).
- **KEYBOARD** — [W3C Understanding WCAG 2.2, SC 2.1.1](https://www.w3.org/WAI/WCAG22/Understanding/keyboard).
- **COLOR** — [W3C Understanding WCAG 2.2, SC 1.4.1](https://www.w3.org/WAI/WCAG22/Understanding/use-of-color).
- **REFLOW** — [W3C Understanding WCAG 2.2, SC 1.4.10](https://www.w3.org/WAI/WCAG22/Understanding/reflow).
- **UX** — [Jakob Nielsen, Usability Metrics, How to Measure](https://www.nngroup.com/articles/usability-metrics/).
- **RECOVERY** — [AWS Reliability Pillar, REL13-BP01](https://docs.aws.amazon.com/wellarchitected/latest/reliability-pillar/rel_planning_for_recovery_objective_defined_recovery.html).
- **NIST** — [NIST AI 600-1, sections 2.2, MEASURE 2.3/2.5, appendix A.1.4](https://tsapps.nist.gov/publication/get_pdf.cfm?pub_id=958388).
- **GOOGLE** — [Google Engineering Practices, Design and Tests](https://google.github.io/eng-practices/review/reviewer/looking-for.html).
- **CHECKLIST** — [Ribeiro et al., Beyond Accuracy: Behavioral Testing of NLP Models with CheckList](https://doi.org/10.18653/v1/2020.acl-main.442).

## Remaining evidence

No implementation/hosting/model has been selected here. Real provider price/retention terms, team budget, independent content reviewers, authorized participants, held-out cases and test measurements are not supplied by these sources. Keep these as design/evaluation/deployment dependencies; do not replace them with internal kickoff references in the academic bibliography.
