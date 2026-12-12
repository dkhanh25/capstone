---
type: "Research Plan"
title: "Research and evaluation"
description: "Hypotheses, recruitment proposals, data feasibility and evaluation methods."
tags: ["research"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:08:31Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"title": "Requirements baseline 1.0", "id": "B1", "resource": "/docs/requirements/baseline-v1.md"}, {"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and research, 2026-11-01"}, {"id": "S01", "resource": "/report/sources/kick-off-extracted.md", "title": "Historical kick-off proposal"}, {"id": "S02", "resource": "/report/sources/ideation-extracted.md", "title": "Ideation proposal and annotations"}, {"id": "S04", "resource": "/report/sources/chat-evidence.md", "title": "Agenda kick-off project chat excerpts"}, {"id": "S05", "resource": "/report/sources/chat-evidence.md", "title": "Topic-selection project chat excerpts"}]
---

# Research and evaluation

> Current preparation follows [D14](../decisions/d14.md) and [RP01/RP05/RP14](../../report/execution-plan.md). The protocols and fixed targets below are historical candidates pending requirements/evaluation review; no completed study or result is implied.

The current direction is selected; research should validate and refine **Option C**, not reopen A-versus-C by default. S02's old decision matrix remains historical planning material; its candidate scores are blank.

## What has and has not happened

Document analysis and project-history review were completed in this scan. The available sources propose personas, pains, interviews, a Wizard-of-Oz prototype, metrics, and data gathering. No completed participant study, coded interview notes, labeled evidence set, or evaluation results were found. Descriptions such as “students struggle with X” must remain hypotheses until supported.

## Hypotheses to test

Historical protocol/targets were [baseline 1.0](../requirements/baseline-v1.md), [the acceptance catalog](acceptance-v1.md) and NFR05/NFR09. The earlier broad recruitment/numeric-TBD language below is historical exploration, not authority to leave those acceptance gates undefined. The initial 8–12 discovery-interview suggestion and the five-person usability gate are different studies; neither is reported completed. External reviewers are optional additional evidence; actual project-contributor publication/annotation review is required as specified.

Since [D11](../decisions/d11.md), focus discovery on students preparing for SWE internships; project/coursework/practice/note availability is not established by selecting the segment. [The 2026-11-01 proposal](../../report/research/phan-muc-va-duy-tri-su-dung.md) supplies H09 rationale and exploratory return metrics; baseline 1.0 now specifies Backend, no-new-upload continuation and weekly opt-in reminders. Sources support hypotheses, not local efficacy. Investigate return after exams separately from leaving after obtaining internships; willingness to pay and business viability remain open.

H01–H05 are defined in [requirements](../requirements/overview.md). Also test H06: users can provide enough meaningful evidence without excessive onboarding; H07: evidence-based explanations are understandable and correctable; H08: users can produce stronger evidence after following a selected activity. H06–H08 are proposed here from the source risks and local annotations.

Interview recent behavior: the last role choice, application/interview, rejected plan, project contribution, assessment disagreement, and learning priority. Ask what artifacts and workarounds were used. Separate observed behavior, participant opinion, researcher interpretation, and product proposal.

S02 suggests 8–12 CS/IT interviewees. This is a **proposed discovery sample**, not completed recruitment or a statistically representative sample. Include students with different years and internship experience; explicitly report the final recruitment criteria and limitations. Consult a small number of experienced engineers for rubric review if feasible; this is a new proposal, not a committed panel.

Use the [Vietnamese research kit](../../report/research/ke-hoach-va-bieu-mau.md) for scripts, note templates, and evidence synthesis.

## Related work and candidate data references

These descriptions were checked against primary pages on 2026-10-18. Detailed hands-on comparison remains pending.

| Reference | Verified description | Implication for this project |
| --- | --- | --- |
| [SFIA Software engineering competencies](https://sfia-online.org/en/sfia-9/sfia-views/software-engineering-competencies) | Provides a software-engineering-oriented view of skills/competencies and advises contextual adaptation. | Candidate vocabulary and criteria reference; curate and justify a role subset instead of claiming all skills apply. |
| [O*NET Software Developers](https://www.onetonline.org/link/details/15-1252.00) | Provides occupational information including tasks and skills for Software Developers. | Candidate occupational context; validate fit to local student and junior-role needs. |
| [roadmap.sh Backend](https://roadmap.sh/backend) | Offers a backend development roadmap. | Compare how a student finds topics versus how our prototype derives actions from personal evidence. Do not claim absent features without checking them. |
| [GitHub Skills / GitHub Learn](https://learn.github.com/) | The former Skills URL currently redirects to Learn; initial retrieval was limited. | Candidate activity reference. Inspect specific exercises before making detailed comparisons. |

The proposed differentiator is a traceable loop connecting personal evidence, role criteria, gaps, actions, and reassessment. This is a product design thesis, not proof that no competing product supports the same loop. LeetCode, Coursera, Udemy, Notion, Obsidian, CVs, GitHub, and job boards appear in brainstorming as adjacent tools or evidence sources; no current feature audit of all these tools was performed.

## Data feasibility work

1. Choose a candidate role and intended level; write a small sourced competency subset.
2. Verify source reuse terms, versions, attribution and update process before importing content.
3. Collect voluntary, anonymized project descriptions with contribution/context, rather than collecting arbitrary repository histories.
4. Have reviewers annotate evidence spans and competency matches. Define ambiguous and insufficient-evidence cases.
5. Preserve a held-out evaluation set; do not tune prompts against all examples and then report that same set as independent validation.

## Evaluation design

| Layer | Proposed question and method | Limitation |
| --- | --- | --- |
| Extraction/mapping | Compare suggested competency labels with reviewer annotations; report precision/recall and unsupported-claim rate. | Results depend on rubric and annotation agreement; framework labels alone are not true proficiency. |
| Gap explanation | Review factual support, criterion coverage, and uncertainty using a predefined rubric. | Requires reviewer agreement; do not substitute eloquence for correctness. |
| Recommendation | Compare relevance/actionability against a generic role roadmap or manual baseline; capture accepted/rejected reasons. | Preference does not demonstrate long-term improvement. |
| Usability | Observe goal → evidence → gap → plan tasks; record completion, errors, time, and explanation comprehension. | Small convenience samples limit generalization. |
| System behavior | Check ownership, invalidation, failure recovery, input validation, latency and cost under declared load. | State hardware, provider, input size, repetition, and percentiles. |
| Progress | Follow a chosen activity and inspect subsequent artifacts and criterion changes. | Longer follow-up is needed; avoid causal claims without an adequate study design. |

Baseline 1.0 now defines numeric quality/load/latency/cost/lifecycle targets, the eight-competency rubric, contributor review protocol and semantic/usability evaluation minimums. Retention/long-term-learning follow-up duration and willingness-to-pay research remain exploratory; no guaranteed outcome is a release claim. Separate selected targets from measured outcomes. A deterministic/manual comparison still helps assess added value from semantic assistance.
