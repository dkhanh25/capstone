---
type: "Project Brief"
title: "Open questions and next work"
description: "Unresolved role, rubric, dataset and implementation choices with the next concrete work."
tags: ["project"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:19:41Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Explicit RP03 approval"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/B approved and full design documentation required"}, {"id": "D17", "resource": "/docs/decisions/d17.md", "title": "RP01 approved and RP02 feasibility requested"}, {"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 review and source-only reporting workflow"}, {"id": "D15", "resource": "/docs/decisions/d15.md", "title": "RP00 audience, goal and personalization direction"}, {"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"resource": "/docs/requirements/baseline-v1.md", "id": "B1", "title": "Requirements baseline 1.0"}, {"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and research, 2026-11-01"}, {"id": "S01", "resource": "/report/sources/kick-off-extracted.md", "title": "Historical kick-off proposal"}, {"id": "S02", "resource": "/report/sources/ideation-extracted.md", "title": "Ideation proposal and annotations"}, {"id": "S04", "resource": "/report/sources/chat-evidence.md", "title": "Agenda kick-off project chat excerpts"}, {"id": "S05", "resource": "/report/sources/chat-evidence.md", "title": "Topic-selection project chat excerpts"}]
---

# Open questions and next work

[D14](../decisions/d14.md) is current: one complete final-product report, incremental refinement, requirements/design before implementation. The [execution plan](../../report/execution-plan.md) gives outputs, dependencies and exit conditions. Prior baselines contain candidate answers, not a final approved contract.

| ID | Question to resolve | Planned checkpoint |
| --- | --- | --- |
| Q01 Academic facts | Official title, course, adviser, submission outline and dates; preserve user-supplied cover values until confirmed | RP00; final submission audit |
| Q02 Audience and outcome | Goal-centered SWE development for students and working engineers; role/skill examples, context and target-relative outcomes | RP00–RP02 |
| Q03 Sources and catalog | Source-selection criteria, catalog breadth, provenance, local level labels and reuse rights | RP05 |
| Q04 Evidence and rubric | Input sufficiency, support semantics, student contribution, corrections, uncertainty and reassessment | RP03–RP05 |
| Q05 Input types | Manual text/links, file formats and import scope; convenience versus ingestion complexity | RP04; RP10 |
| Q06 Annotation and evaluation | Available reviewers, label procedure, disagreement, development/evaluation separation and data access | RP05; RP14 |
| Q07 Complete functional scope | Review all FR01–FR16; distinguish final capabilities from early delivery slices | RP04 |
| Q08 Return without new uploads | Feasible actions, result-linked feedback, re-entry after interruption, user-controlled reminders and limits on progress claims | RP03–RP04; RP12 |
| Q09 Architecture and technology | Drivers, alternatives and justified choices for application/data/model inference and serving inputs | RP09–RP13 |
| Q10 Data lifecycle | Ownership, edits/deletion, revisions/history, provider boundary and actual operational needs | RP03; RP06; RP10–RP11; RP15 |
| Q11 Quality and cost targets | Measurable scenarios with rationale and workload; old numeric limits are candidates to review | RP06; RP14 |
| Q12 Effectiveness and limitations | Usability versus evidence changes versus actual skill growth; what can legitimately be concluded | RP01–RP02; RP14; final results |

## Next concrete output

RP06 quality baseline is approved under [D25](../decisions/d25.md), including conditional later relaxation with retained implementation evidence and explicit change records. [RP07](../../report/research/rp07-use-cases.md) now specifies twelve UC families and four diagram views, with all included FR ACs mapped to steps. Review branch/rejoin/outcome and actor scope; then develop RP08 dynamic/domain models. Content publication, actual provider/budget/reviewer/participant/deployment choices and measured outcomes remain open at their design/evaluation checkpoints.
