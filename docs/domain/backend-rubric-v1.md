---
type: "Domain Contract"
title: "Backend task and evidence rubric 1.0"
description: "Eight scoped competencies, observable targets and conservative evidence interpretation rules."
tags: ["domain", "requirements", "rubric"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:08:31Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "B1", "resource": "/docs/requirements/baseline-v1.md", "title": "Requirements baseline 1.0"}, {"id": "tasks", "resource": "/docs/references/finalization-2026-11-01.md", "title": "Task sources and local-synthesis limits"}, {"id": "R", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "Earlier technical task references"}]
x-baseline-version: "1.0"
x-specification-state: "baselined"
---

# Backend task and evidence rubric 1.0

> Historical role-specific prototype, not the current product rubric. Use [the RP05 SWE catalog/rubric draft](skill-catalog-and-rubric.md); no automatic mapping of old levels into new task tags.

> Historical input pending its milestone. [RP04 FR proposal](../requirements/functional/index.md) is current for functional review; old fixed catalog/count/cadence/AT conditions are not current authority.

> Prototype scope 1.1 uses BE01, BE02 and BE07 at one scoped task target. The remaining groups and bands below are reference material, not prototype gates. See [baseline 1.1](../requirements/baseline-v1-1.md).

This fixes the v1.0 product vocabulary and initial catalog scope; it is not an employer standard, empirical finding or already human-published competency dataset. The catalog uses original task descriptions with source links. Exact publication review/reuse checks are required by FR15 before live goals can select it.

## Observable targets

Role: **Backend internship preparation**. Default task target: **L2** for each BE01–BE08. The student may choose a smaller learning focus; an assessment always displays the subset considered. Every target below has three atomic conditions, identified `BE01-C1` through `BE08-C3` in column order. All three are mandatory for supported L2 in that competency. Sources motivate task content; the project supplies all target levels and extra test conditions.

| ID / competency | C1 | C2 | C3 | Source basis |
| --- | --- | --- | --- | --- |
| BE01 HTTP API behavior | Specify and implement a small resource endpoint with an explicit request/response contract | Demonstrate the successful response and data shape with an example | Demonstrate and explain an unsuccessful request/absent-resource response consistent with that contract | T01; R10 backend testing; error-case scope is local |
| BE02 Input validation and errors | Define at least two relevant input constraints | Show invalid input rejected with useful feedback without the unintended write | Demonstrate one valid and one invalid input test and explain the behavior | T02; R10 testing; REST-specific extensions are local |
| BE03 Authentication flow | Implement or adapt a scoped login flow and identify the student's own contribution | Show authenticated access and failed login/token/session behavior | Explain where identity is checked and what the application trusts in that chosen flow | R06/R07/R10 token authentication |
| BE04 Authorization and ownership | Define an explicit access policy for one protected operation/resource | Demonstrate permitted access and denied access for another identity/role | Explain the authentication-versus-authorization distinction and the policy decision point | T05; cross-owner example is a local extension |
| BE05 Relational data access | Model a small relational data entity and a relevant relationship or constraint | Show a write and retrieval/query through the chosen application data layer | Show one constraint/failure case and explain the resulting data state | T03; constraint/failure additions are local |
| BE06 Multi-step consistency | Define the all-or-nothing expectation of a small multi-step update | Show its successful state and a deliberately induced mid-operation failure | Demonstrate and explain whether partial state remains and how the chosen transaction boundary addresses it | T04; local demonstration task, not production scaling certification |
| BE07 Backend integration testing | Define the intended backend behavior and test setup | Provide repeatable success and failure tests across API/application/data boundaries | Include results and explain an assertion that would detect a plausible regression | R10 backend testing |
| BE08 Explanation and debugging | Identify the student's own code path and one concrete unexpected behavior | Document a reproduction, investigation and a justified correction | Supply a before/after observation or regression check and explain a relevant implementation mechanism | R07 architecture; R10 testing; debugging rubric locally authored |

R keys resolve in [the November research record](../references/elicitation-2026-11-01.md); T keys resolve in [the task source record](../references/finalization-2026-11-01.md). Queues, brokers, caching and storage scaling are later exploration topics, not absent requirements that mark all internship candidates deficient.

## Task-depth bands

| Band | Observable meaning | Interpretation boundary |
| --- | --- | --- |
| L1 Guided execution | Run a sourced example and identify the changes personally made | Does not establish independent implementation |
| L2 Independent scoped implementation | Meet the three selected target conditions with identifiable personal work, results and a contextual explanation | Applies to the chosen task, not every system or the whole profession |
| L3 Explain/adapt/debug | In addition to L2, explain the relevant mechanism and demonstrate a changed requirement or unfamiliar failure with a regression check | A confident paragraph alone does not prove the adaptation was performed |
| L4 Justify/evaluate under constraints | In addition to L3, compare two plausible approaches using stated constraints and observable measurements/results; state limitations | Not a seniority or production-operations certificate |

For a specific task, the estimate cannot exceed the highest band whose mandatory conditions have supported evidence. L2 requires C1–C3; L3/L4 add the listed conditions and retain L2 requirements. If no band has adequate support, show **no supported estimate** and, if useful, a clearly tentative candidate band/question. Do not infer L1 solely because L2 lacks evidence; L1 also needs its own demonstrated guided-task evidence. L3/L4 are optional exploration for v1.0, not mandatory core completion gates.

## Evidence support and attribution

| State | Interpretation |
| --- | --- |
| supported | Submitted material concretely supports the scoped observable condition, including personal contribution/context; implementation claims include an artifact excerpt and result or observable demonstration description |
| partial | Relevant support exists but part of the condition, context or result is missing |
| insufficient | No usable support for this condition, including link-only, topic mention, unrelated evidence or unsupported claim |
| conflicting | Relevant claims/artifacts materially disagree; request clarification rather than silently choose the positive one |

Record source separately: self-report, submitted artifact/excerpt, recorded task answer, or independently observed demonstration only if one actually occurred. Submitted content remains **user-supplied and authenticity-unverified**; supported means support within that submitted material, not verified authorship or truth outside it. A technical note can support an explanation condition but cannot alone prove code execution. A coding-practice artifact can support its scoped reasoning/testing; it does not imply authentication or database capability.

Combine condition support for the competency target conservatively: any material conflict yields conflicting; otherwise all C1–C3 supported yields supported; some relevant support without all conditions yields partial; no relevant support yields insufficient. More repeated claims do not automatically upgrade a condition. A model must cite valid evidence spans and explain its interpretation; the student can correct an association without certifying the underlying ability. Do not add probabilities, weighting, recency decay or numerical mastery formulas in v1.0.

## Changes and comparison

One assessment pins goal, selected conditions, evidence revisions, reviewed mappings, catalog/rubric and method version. New material can change support; a corrected method/catalog can change interpretation without indicating learning. Unselected evidence is outside scope, not absent. Inactivity changes no ability estimate. Deleted source content removes/redacts content-bearing dependent history under NFR07, which takes precedence over snapshot immutability.

## Calibration examples to label before release

1. “Used Spring/Redis” without contribution/result → insufficient for implementation conditions.
2. A guided login example plus identified edits/results → consider L1; do not infer L2 independence.
3. A personal API excerpt, success/failure test results and contextual explanation covering BE01-C1–C3 → possible supported L2 for BE01, while other competencies remain unknown.
4. Team project without attributable contribution → partial/insufficient, depending on the exact condition; ask about personal work.
5. A positive self-report contradicted by a failed supplied test → conflicting for the affected condition.
6. A skipped review with no new evidence → unchanged assessment/date; offer a next action.

These are constructed annotation examples, not participant findings. NFR09 defines held-out data composition, independent contributor labeling and evaluation thresholds. Roles/reviewer identities must be filled with actual contributions at evaluation/publication time; the specification invents none.
