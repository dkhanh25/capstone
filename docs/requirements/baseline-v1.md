---
type: "Requirements Baseline"
title: "Requirements baseline 1.0"
description: "Complete MVP scope and acceptance assumptions for moving from elicitation to solution design."
tags: ["requirements", "baseline"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:44:11Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "U20261101-F", "resource": "/docs/references/finalization-2026-11-01.md", "title": "User request to finalize requirements now"}, {"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and bounded external research"}, {"id": "D11", "resource": "/docs/decisions/d11.md", "title": "Internship-preparation direction"}]
x-baseline-version: "1.0"
x-specification-state: "baselined"
---

# Requirements baseline 1.0

> Historical baseline 1.0. [Baseline 1.1](baseline-v1-1.md) replaces its prototype scope and gates.

## Authority and state

The user asks to finalize FR/NFR now before technical approaches, architecture or report finalization. This version resolves product choices into a complete working specification. These are assistant-selected design defaults under that request; it does not claim separate human sign-off on each sentence, completed research or a working implementation.[^U20261101-F]

`x-specification-state: baselined` means complete enough for design against version 1.0. `x-requirement-state: proposed` and pending content review remain until actual acceptance evidence exists. That review state is not a missing requirement definition and does not require reopening settled choices before preparing solution options. Numbers are testable pilot targets, not past measurements. Source-backed tasks still require actual catalog publication review.

## Product and scope

Target: CS/IT students preparing for SWE internships who can describe coursework, personal/team projects, coding practice or technical notes. **Backend internship preparation is the single v1.0 role.** Use a language-neutral, eight-competency catalog with L2 scoped-task targets, detailed in [the rubric contract](../domain/backend-rubric-v1.md). Source examples may use Spring or Node; they do not choose this application's stack.

Product outcome: inspectable interpretation of the student's evidence, a justified gap/uncertainty, an editable next action and a reflective history. No universal readiness pass mark, competence certification, guaranteed retention or hiring outcome.

| Capability | MVP records |
| --- | --- |
| Private account, ownership and lifecycle | FR01 |
| One active goal and published criteria | FR02–FR03 |
| Manual evidence and reviewed mappings | FR04–FR05 |
| Qualified assessment and explained gaps | FR06–FR07 |
| Plan, reviews and optional usefulness feedback | FR08–FR10 |
| Controlled weekly review reminders | FR13 |
| Catalog curation/publication | FR15 |
| Guided next action and return after interruption | FR16 |

**13 MVP FR, 9 MVP NFR; 3 deferred FR.** FR11 structured self/peer ratings, FR12 custom competencies and FR14 linked imports are excluded from v1.0 release acceptance. All 16 FR retain stable identities. Self-reported text and reflective notes are still allowed under FR04/FR09; deferring FR11 does not prohibit those input types. No public sharing, mentor/social network, paid-course marketplace, daily leaderboard, multi-role planning, repository scraping, binary document ingestion or automatic code execution.

## Input, output and state contracts

- Manual text/excerpts with optional reference URLs; links are not fetched. Per account: 100 live items. Per item: 10,000 characters and five links. Per AI request: at most five selected items/50,000 characters, not implicit whole-account access. Unicode character limits are product limits, independent of provider token counts.
- One active goal pinned to a published role/catalog/rubric version. Optional deadline/time budget; student focus can select fewer core criteria without changing role defaults. Up to five active activities; one to three proposed next activities per request.
- AI outputs cite valid criterion IDs and exact evidence spans. Mapping review is confirmation of association, not independent verification. No accepted mapping still permits explicit insufficient-evidence assessment.
- Four task-depth bands and four evidence-support states are separate from source attribution. Activity completion, evidence coverage and level interpretations are separate outputs. No new signal means no claimed competence gain/loss; method/rubric changes are reinterpretations.
- Plans use planned/in_progress/blocked/completed/skipped/paused states; active activity limits count planned, in_progress and blocked. Resuming a paused or previously completed activity obeys the active limit and preserves earlier outcome/history. Proposed mappings use proposed/confirmed/corrected/rejected; corrected mappings retain the original assertion. Assessments are current/stale/historical/redacted, independent of their support states. AI operations are pending/succeeded/failed/canceled; timeout is a failure reason, not indefinite pending.
- Weekly opt-in reminder: one checkpoint per rolling seven days, in-app due entry and one logical email notification for that checkpoint; bounded retries/ambiguous delivery follow FR13. Email is neutral and private content requires sign-in. Snooze retains the checkpoint; no accumulated missed-reminder campaign. Implementation/provider is a later choice.
- Delete is immediate for app visibility, active-content purge within 24 hours, backups expire within 30 days and deletion markers replay before restoration. Content-bearing mixed-input history is redacted when its source is deleted. Export and restore details are normative in NFR07.

## Quality and validation gates

All applicable ACs in the [quality records](quality/index.md) are release gates. The complete, canonical definitions are there; these are orientation values:

| Concern | v1.0 target |
| --- | --- |
| Isolation, traceability and reference integrity | No unauthorized access; complete required metadata; invalid/fabricated references rejected |
| Core response | p95 ≤ 2 seconds at the declared 10-session pilot load |
| AI operation | Acknowledge ≤ 2 seconds; terminal success/failure ≤ 90 seconds; at most two provider attempts |
| AI usage/cost | One active operation/account; 20 starts/rolling 24h; USD 0.25 reserved/request; USD 30/month pilot cap |
| Usability | At least 4/5 complete the defined first loop ≤ 15 minutes; understand uncertainty; returning check-in ≤ 3 minutes |
| Mapping alignment | At least 40 held-out units; micro-precision ≥ .80, micro-recall ≥ .70 under NFR09 composition rules |
| Gap/action quality | At least 16/20 held-out cases meet all rubric checks |
| Recovery | Daily backup, RPO ≤ 24h, demonstrated RTO ≤ 4h; content/export lifecycle per NFR07 |

No numeric retention, skill-growth or willingness-to-pay result is asserted or made a guaranteed product behavior. Measure meaningful return and user outcomes separately. Numeric gates can be revised only through a versioned change with rationale, conditions and affected ACs; do not silently change a target to conceal failure.

## Definition of done and next stage

**Specification done now:** scope disposition for every FR; trigger/input/outcome/failure cases; named rubric and data limits; measurable quality conditions; AC IDs; test scenario and report traceability; explicit separation of remaining research from architecture decisions.

**Release still requires execution:** actual source implementation; publication/reuse review of the catalog; held-out annotation and evaluation; authorized usability recruitment; measured latency/cost/deletion/restore results; no unresolved failing MVP AC. These are validation obligations, not undefined requirements. Architecture/provider/hosting decisions must show how they meet these contracts; a budget ceiling does not authorize spending.

Use [the acceptance catalog](../research/acceptance-v1.md) to produce requirement-driven solution options next. This task defines no application architecture or implementation stack and does not populate the LaTeX skeleton. The [Vietnamese report draft](../../report/requirement-elicitation.md) presents the baseline and the limits of the elicitation evidence.

[^U20261101-F]: [Finalization request and interpretation](../references/finalization-2026-11-01.md). The human requested completion; the detailed choices here were authored by the assistant and remain pending content review.
