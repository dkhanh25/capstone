---
type: "Domain Contract"
title: "SWE catalog and evidence interpretation rubric"
description: "RP05 proposal: observable criteria, local depth tags, evidence support and publication contract."
tags: ["requirements", "RP05"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:19:41Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "SWEBOK", "resource": "https://ieeecs-media.computer.org/media/education/swebok/swebok-v4.pdf", "title": "IEEE Computer Society, SWEBOK Guide v4.0a"}, {"id": "NASA", "resource": "https://www.nasa.gov/reference/appendix-c-how-to-write-a-good-requirement/", "title": "NASA, Appendix C: How to Write a Good Requirement"}, {"id": "GOOGLE", "resource": "https://google.github.io/eng-practices/review/reviewer/looking-for.html", "title": "Google Engineering Practices: What to look for in a code review"}, {"id": "PYTEST", "resource": "https://docs.pytest.org/en/stable/how-to/parametrize.html", "title": "pytest: How to parametrize fixtures and test functions"}, {"id": "OWASP", "resource": "https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html", "title": "OWASP Authorization Cheat Sheet"}, {"id": "PG", "resource": "https://www.postgresql.org/docs/19/transaction-iso.html", "title": "PostgreSQL 19: Transaction Isolation"}, {"id": "MIT", "resource": "https://missing.csail.mit.edu/2026/version-control/", "title": "MIT Missing Semester 2026: Version Control"}, {"id": "OTEL", "resource": "https://opentelemetry.io/docs/concepts/signals/traces/", "title": "OpenTelemetry: Traces"}, {"id": "PROV", "resource": "https://www.w3.org/TR/prov-o/", "title": "W3C PROV-O section 3.1"}]
---

# SWE catalog and evidence interpretation rubric

**Semantic direction approved under [D23](../decisions/d23.md); no catalog publication or empirical calibration is claimed.** Implements the content semantics required by FR03/FR05/FR06/FR07/FR12/FR15 under [approved RP04](../decisions/d21.md). [RP03 terms and rules](behavior-contracts.md) remain authoritative. This replaces the old Backend rubric as the current proposal, without reclassifying historical assessments.

Current choices and alternatives are recorded in [D22](../decisions/d22.md); accepted as a semantic specification, not measured calibration.

## 1. Source facts and project choices

SWEBOK organizes generally accepted SWE knowledge into 18 knowledge areas; it is a coverage reference, not this application's proficiency scale [SWEBOK]. NASA supplies requirement-writing guidance [NASA]. The sources below describe technical practices. **The selection of eight starter areas, the criteria wording, D1–D3 and support anchors are local project definitions, accepted for specification under D23.** None is a source-certified or empirically validated employment standard. Coverage of these examples is not coverage of all SWE; omitted areas are not learner deficits. Initial content is expandable through the same review process, without a fixed count in the product contract.

## 2. Independent meanings

| Dimension | Meaning and boundary |
| --- | --- |
| Goal target | Owner-selected criterion versions and intended context. Catalog membership alone does not make a criterion mandatory. |
| Task depth | D1: demonstrate/specify a bounded behavior; D2: explain/verify its mechanism or failure; D3: adapt/compare under a changed constraint. Labels describe a task, not a person's seniority. No automatic inheritance from D3 to D1/D2. |
| Evidence support | supported: submitted material addresses all required conditions in scope; partial: at least one required condition is supported and others are missing; insufficient: no required condition has usable support; conflicting: applicable submitted statements/results contradict each other on a required condition. Missing material is not a contradiction. |
| Origin and attribution | Self-report, owner-supplied artifact/excerpt, or reported external opinion; record reported author/contribution separately from uploader. A repository/project is not automatically individual work. |
| Currentness | current/stale/historical/redacted, separate from support. Corrections and changed criterion/context require reconsideration, not a silent overwrite. Time alone does not prove loss of skill. |

Never average support states into a competence percentage, rank users, or infer skill from streaks, attendance, keyword mentions or completed action checkboxes. A self-report can establish that a person expressed a belief; it cannot alone establish the claimed technical result. A written explanation can support an explanation criterion without proving execution. Uploaded code may support a code-structure condition; it does not prove a run. A submitted run record supports a **reported** demonstration, not platform-verified execution or artifact authenticity. The selected scope does not run code or fetch links.

## 3. Criterion and source contract

Every publishable criterion needs: stable ID and immutable version; domain/title; observable task and depth tag; goal applicability/context; individually named required conditions; optional enrichments (excluded from the support decision); acceptable evidence and explicit inference limits; support anchors; concrete sufficient/missing/conflicting examples; prerequisites if genuinely necessary; source URL/title/version/access date/locator; source-backed claim versus local adaptation; reuse/attribution status; content review record and publication/retirement state. Absent prerequisites mean none, not an implicit curriculum.

Identity is criterion ID + version, not title alone. Pin criterion/source/rubric versions, goal context revision, evidence revision and cited segment, generation method/configuration identity and user mapping decision in each assessment. This is an application contract inspired by entity/activity/agent provenance [PROV], not a requirement to implement RDF. A mapping confirmation establishes relevance, not correctness or competence.

For starter rows below, the sentence is a candidate task, **not a ready-to-publish complete rubric**. Except TST-02 worked below, its condition breakdown, support examples and content review must be completed before publication. [RP18](../../report/research/rp18-catalog-criteria.md) now drafts five of them in full, TST-02 included; none is reviewed or published. This avoids passing polished labels off as reviewed content. Naming a framework in a source does not select the application's stack.

## 4. Starter catalog, original candidate wording

### SWE-REQ: Requirements and acceptance

Content basis: [NASA](https://www.nasa.gov/reference/appendix-c-how-to-write-a-good-requirement/); domain selection also informed by [SWEBOK]. These are local task proposals.

- **SWE-REQ-01**, candidate version 0.1, **D1**: Identify a bounded user outcome, its context and an observable acceptance condition.
- **SWE-REQ-02**, candidate version 0.1, **D2**: Explain an ambiguity or conflicting requirement and show how a revised condition distinguishes acceptable from unacceptable behavior.
- **SWE-REQ-03**, candidate version 0.1, **D3**: Compare requirement alternatives after a changed constraint and justify the revised scope and verification consequences.

### SWE-DES: Software design

Content basis: [GOOGLE](https://google.github.io/eng-practices/review/reviewer/looking-for.html); domain selection also informed by [SWEBOK]. These are local task proposals.

- **SWE-DES-01**, candidate version 0.1, **D1**: Describe responsibilities and an interaction that achieves a stated software behavior.
- **SWE-DES-02**, candidate version 0.1, **D2**: Explain a coupling or complexity problem using a concrete change or failure scenario.
- **SWE-DES-03**, candidate version 0.1, **D3**: Compare design alternatives under a changed constraint and justify a trade-off with a stated limitation.

### SWE-IMP: Implementation and debugging

Content basis: [GOOGLE](https://google.github.io/eng-practices/review/reviewer/looking-for.html); domain selection also informed by [SWEBOK]. These are local task proposals.

- **SWE-IMP-01**, candidate version 0.1, **D1**: Provide a code excerpt implementing a bounded behavior with explicit inputs, outputs and error handling.
- **SWE-IMP-02**, candidate version 0.1, **D2**: Explain a defect from a reproducible symptom through its cause and a relevant correction.
- **SWE-IMP-03**, candidate version 0.1, **D3**: Adapt an implementation to a changed constraint and compare correctness or complexity consequences using stated evidence.

### SWE-TST: Test design and interpretation

Content basis: [PYTEST](https://docs.pytest.org/en/stable/how-to/parametrize.html); domain selection also informed by [SWEBOK]. These are local task proposals.

- **SWE-TST-01**, candidate version 0.1, **D1**: Specify normal, boundary and invalid cases with input and expected outcome tied to a stated behavior.
- **SWE-TST-02**, candidate version 0.1, **D2**: Explain how a concrete test distinguishes a faulty behavior from the intended behavior, using the test assertion and a stated fault.
- **SWE-TST-03**, candidate version 0.1, **D3**: Revise a test strategy for a changed constraint and compare detection benefits and remaining limitations.

### SWE-SEC: Authorization reasoning

Content basis: [OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html); domain selection also informed by [SWEBOK]. These are local task proposals.

- **SWE-SEC-01**, candidate version 0.1, **D1**: State the subject, resource and action of a permission rule and a denied case.
- **SWE-SEC-02**, candidate version 0.1, **D2**: Explain how an unauthorized direct request is rejected using an explicit ownership or permission check.
- **SWE-SEC-03**, candidate version 0.1, **D3**: Compare permission designs after a role/resource change and justify checks and residual risks.

### SWE-DAT: Data integrity and concurrency

Content basis: [PG](https://www.postgresql.org/docs/19/transaction-iso.html); domain selection also informed by [SWEBOK]. These are local task proposals.

- **SWE-DAT-01**, candidate version 0.1, **D1**: Describe a data invariant and a transaction boundary that protects a bounded operation.
- **SWE-DAT-02**, candidate version 0.1, **D2**: Explain a concurrent execution anomaly through an explicit interleaving and its effect on an invariant.
- **SWE-DAT-03**, candidate version 0.1, **D3**: Compare concurrency-control alternatives for a changed workload and explain consistency, retry or throughput consequences.

### SWE-CHG: Versioned change and collaboration

Content basis: [MIT](https://missing.csail.mit.edu/2026/version-control/); domain selection also informed by [SWEBOK]. These are local task proposals.

- **SWE-CHG-01**, candidate version 0.1, **D1**: Present a versioned change with its purpose and the relevant before/after content.
- **SWE-CHG-02**, candidate version 0.1, **D2**: Explain how history or a branch comparison identifies the cause and contribution of a change.
- **SWE-CHG-03**, candidate version 0.1, **D3**: Compare ways to integrate a conflicting change and justify the chosen resolution with a verification plan.

### SWE-OPS: Observability and troubleshooting

Content basis: [OTEL](https://opentelemetry.io/docs/concepts/signals/traces/); domain selection also informed by [SWEBOK]. These are local task proposals.

- **SWE-OPS-01**, candidate version 0.1, **D1**: Identify request steps and relevant trace context for a stated software interaction.
- **SWE-OPS-02**, candidate version 0.1, **D2**: Use a provided trace excerpt to explain a suspected failure or latency location and what remains unproven.
- **SWE-OPS-03**, candidate version 0.1, **D3**: Compare instrumentation alternatives for a changed failure scenario, including diagnostic benefit and collection limitations.

## 5. Worked criterion SWE-TST-02, candidate 0.1

**Title:** Explain why a test detects a stated fault. **Depth:** D2. **Context:** owner-selected software behavior and submitted test excerpt; no language/framework prerequisite. **Sources:** Google “Tests” calls for checking whether tests detect broken code; pytest “parametrize” illustrates explicit inputs and expected results [GOOGLE, PYTEST]. D2 and the conditions below are project adaptations, not levels defined by those sources.

Required conditions (all required for supported):

- **R1:** State intended behavior, relevant input and expected outcome, with the submitted test/assertion identifiable.
- **R2:** Identify a concrete faulty behavior and connect it to the test input and the assertion that would distinguish it.
- **R3:** Explain the distinction and its limit: what the assertion observes and what it leaves untested. A reasoned counterexample is enough; runtime execution is not required for this explanation task.

Optional enrichment: reported before/after test output, minimized reproduction, or comparison with another test design. None is mandatory and none upgrades support without R1–R3. No prerequisite criterion. Accept annotated test excerpts, a short case table or a technical explanation with identifiable supplied artifacts. A URL alone is not read evidence. Tutorial-derived material is permissible with attribution; copying alone does not establish the explanation. Personal contribution must be stated for team artifacts.

| Support | Anchor |
| --- | --- |
| supported | R1–R3 addressed coherently with supplied locators; qualify as support for this explanation, not verified runtime skill. |
| partial | At least one of R1–R3 supported, another absent; name exactly what is missing. |
| insufficient | Only “I know unit testing”, a link, unexplained borrowed work, or unidentifiable contribution supplies no usable support for R1–R3. |
| conflicting | Applicable artifact/explanation contradicts a required condition; cite both sides and request clarification rather than select the convenient side. |

Example intended behavior: accept an integer attempt count from 1 through 5 inclusive, otherwise reject it. A case for input 0 expects rejection. A proposed fault accepts 0 because its lower-bound check uses `< 0` instead of `< 1`. An assertion requiring rejection distinguishes this fault; it does not test the upper bound or non-integer inputs. This supports R1–R3 as a written explanation, without claiming tests ran. For this example, a passing-code excerpt that actually accepts 0 and an asserted execution log claiming rejection for the same revision/input conflict; different revisions do not automatically conflict.

Publication status: draft, reviewer unassigned, no independent content review yet. Owner approval of RP05 does not itself establish criterion calibration or authorize a fabricated expert-review record.

## 6. Interpretation procedure and change effects

1. Select goal/context and explicit criterion versions; show any unmatched goal as a catalog-coverage limitation, not a user deficiency. Offer FR12 private criterion authoring if appropriate.
2. Establish supplied segment identity, origin and stated individual contribution. Do not resolve an unread URL or infer authorship from upload.
3. Map only relevant material; evaluate each required condition against cited support/counterevidence. Resolve whether revisions/context are comparable before calling a conflict. Ambiguous mapping or contribution triggers clarification.
4. Derive support using section 2 and the criterion anchors. An applicable unresolved contradiction takes precedence over complete or partial positive support; otherwise use supported if all required conditions have support, partial if some do, and insufficient if none do. Present condition-by-condition rationale, limits, provenance and currentness. Model output remains a proposal; owner correction is recorded separately, not converted into proof.
5. Missing evidence suggests a clarification/artifact request; a stated learning need suggests practice; conflicting evidence suggests reconciliation; supported evidence may suggest a chosen deeper/different task. Do not prescribe remedial learning solely from missing input.
6. On evidence, mapping, criterion, goal or method revision, preserve old reasoning and mark dependent interpretation for reconsideration. A new inference method alone is not learning progress; compare like contexts and identify what actually changed. Return after inactivity first reviews feasibility/goal context, without automatic demotion or erasing history.

Private FR12 criteria retain owner/version, original wording, declared condition and source attribution. They may support contextual interpretation, but no automatic shared level equivalence or catalog publication. A criterion with unclear conditions must be clarified before assessing it.

## 7. Content governance and remaining work

Proposed lifecycle: draft → content review → published; corrections create a new version; retirement prevents new selection while preserving referenced historical interpretation. FR15 authorization and actual lifecycle design follow RP07–RP10. Keep content review separate from owner mapping confirmation.

Before publishing, an assigned contributor checks source meaning/locator, original phrasing and permitted reuse, coherent required conditions, alternate interpretations and representative examples; another review is desirable for disagreements but no reviewer or expert consensus is claimed. External links do not authorize copying source text at scale. Current use is original paraphrase plus attribution; broader reuse requires checking the specific license/terms. Source changes or unavailable URLs are recorded; do not silently rewrite prior versions.

[Calibration cases](../research/rubric-calibration-cases.md) are authored synthetic examples for discussing consistency, not annotated ground truth or evaluation results. Content review and a separate held-out evaluation set remain open. Numerical quality thresholds belong to RP06; inference implementation/contracts to RP11; evaluation protocol/results to RP14. No source-backed task-level labels or cross-domain score are claimed.
