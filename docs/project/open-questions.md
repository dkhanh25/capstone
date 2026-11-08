---
type: "Project Brief"
title: "Open questions and next work"
description: "Unresolved role, rubric, dataset and implementation choices with the next concrete work."
tags: ["project"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:44:11Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"resource":"/docs/requirements/baseline-v1.md","id":"B1","title":"Requirements baseline 1.0"},{"id":"U20261101","resource":"/docs/references/elicitation-2026-11-01.md","title":"User direction and research, 2026-11-01"},{"id":"S01","resource":"/report/sources/kick-off-extracted.md","title":"Historical kick-off proposal"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"},{"id":"S04","resource":"/report/sources/chat-evidence.md","title":"Agenda kick-off project chat excerpts"},{"id":"S05","resource":"/report/sources/chat-evidence.md","title":"Topic-selection project chat excerpts"}]
x-baseline-version: "1.0"
---

# Open questions and execution obligations

> Prototype scope 1.1: provider/runtime, context shortlist quality and projection reuse are open design/measurement decisions. The scope and release gates below describe 1.0; see [current baseline](../requirements/baseline-v1-1.md).

[Baseline 1.0](../requirements/baseline-v1.md) fixes the requirements needed for solution design. This register keeps stable Q IDs but distinguishes settled product contracts from implementation/evaluation work. No implementation, participant result, reviewer commitment or formal school approval is inferred.

| ID | Current disposition | Next concrete obligation | Blocks specification? |
| --- | --- | --- | --- |
| Q01 Academic title/adviser/deadlines | Administrative facts remain unverified | Obtain official title, schedule and required outline before final submission | No; blocks official cover/timeline assertions |
| Q02 First role/target | Fixed for v1.0: Backend internship preparation; eight competencies with L2 task targets, optional smaller student focus | Use the rubric contract; validate fit in discovery without claiming an industry pass mark | No |
| Q03 Sources/dataset/reuse | Scope and source-seed workflow specified, original task descriptions supplied | Complete reuse checks, actual publication reviewer/date and validated catalog artifact under FR15 before live publication | No; release gate |
| Q04 Evidence/rubric | Defined: four scoped task-depth bands, four support states, separate source attribution | Annotate calibration/held-out cases and measure NFR09 | No; validation obligation |
| Q05 Input types/formats | Fixed: manual text/excerpts and reference URLs; limits in FR04; no automatic fetching/binary ingestion | Build input forms and test sufficiency/entry effort with target users | No |
| Q06 Reviewers/reference labels | Publication reviewer is an actual project contributor; held-out labels require two independent contributors and adjudication | Agree actual people/availability before evaluation; record real names/roles, not invented external expertise | No; publication/evaluation gate |
| Q07 MVP scope | Fixed: 13 MVP FR, 9 NFR; FR11/12/14 deferred | Implement/verify against the acceptance catalog; new scope requires a version change | No |
| Q08 Planning cadence/reminders | Fixed: goal/evidence personalization, optional constraints, weekly opt-in in-app/email workflow and explicit caps | Choose delivery/scheduling implementation; test snooze/pause/dedup, measure usefulness separately | No |
| Q09 Stack/provider/deployment | Intentionally unselected; behavioral/budget contracts specified | Compare solution options against the baseline, including privacy, cost reservations and deadlines; no spending is authorized by the ceiling | No; next technical stage |
| Q10 Lifecycle | Fixed: immediate app invisibility, 24h active purge, ≤30-day backup retention and deletion replay; owner export | Implement/test actual provider retention boundary and backup/restore under NFR01/NFR07 | No; provider/live-data gate |
| Q11 Numeric quality/cost | Fixed pilot targets in NFR05/06/07/09; unmeasured | Benchmark and report results; revise only through versioned rationale rather than leaving TBD | No; release gate |
| Q12 Progress/effectiveness/business | Product behavior and observation protocol specified; retention, skill improvement and willingness to pay unvalidated | Run consented usability/pilot follow-up; distinguish meaningful return, artifact change, hiring self-report and costs | No; limits claims of effectiveness |

## Next sequence

1. Use the completed requirement/rubric/acceptance contracts to compare technical approaches and model important workflows. Do not reopen every product choice merely because empirical validation has not happened.
2. Produce a small catalog publication artifact, a deterministic/manual interpretation baseline and declared development/held-out examples; obtain actual contributor reviews.
3. Implement one goal → evidence → mapping review → assessment/gap → action → review slice, including privacy, no-new-input and failure/lifecycle cases.
4. Verify all MVP ACs; run the declared usability and semantic evaluation with real authorization and report failures as well as successes.
5. Prepare the final report using actual evidence and school format; retain proposal/target tense wherever execution has not occurred.

The [first ideation worksheet](../../report/research/ideation-va-khoang-trong.md) and [research proposal](../../report/research/phan-muc-va-duy-tri-su-dung.md) retain historical exploration. For current contracts use [baseline 1.0](../requirements/baseline-v1.md), not earlier “still open” wording.
