---
type: "Documentation Coverage Register"
title: "Complete requirements, design and diagram coverage"
description: "Required report artifacts tracked independently from implementation progress under D18."
tags: ["report", "traceability", "planning"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:37:05+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Explicit RP03 approval"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "Full specification/design regardless of implementation progress"}, {"id": "SAMPLE", "resource": "/report/sources/examples/reference-report-guide.md", "title": "Inspected sample structure/page map"}]
---

# Complete requirements, design and diagram coverage

Internal register, not an academic source or claim of completed design. The [sample guide](../../report/sources/examples/reference-report-guide.md) informs breadth/depth; no sample stack/business/page count is imported. Every committed capability requires specification, appropriate behavior models, design and verification coverage even if implementation is incomplete.

| ID | Deliverable / milestone | Current state | Evidence needed to close |
| --- | --- | --- | --- |
| C01 | Charter/context/problem, RP00–RP01 | User accepted | Consistent narrative, scope and actual external citations |
| C02 | Related work/objectives/feasibility, RP02 | B accepted | D18 records review; unrun comparisons and engineering assumptions remain explicit |
| C03 | Stakeholders/actors/permissions/glossary/rules, RP03 | User reviewed, D19 | Approved behavior-contracts.md, RP03 review view and embedded context diagram; detailed AC/transition work remains at later gates |
| C04 | Complete functional disposition, RP04 | User approved under D21: 15 included FR, 82 AC and FR14 exclusion | FR01–FR16 kept/changed/merged/not-selected with rationale; committed FR has actor/trigger/output/AC/UC |
| C05 | Catalog/rubric semantics, RP05 | Semantic specification user-approved under D23; content expansion/publication and independent calibration remain open | Sourced criteria, local labels, evidence examples and actual content-review plan |
| C06 | Quality scenarios, RP06 | User-approved baseline under D25; runtime measurements remain unverified | All NFR01–NFR09 reviewed with measurement/justified targets, workload and lifecycle/failure cases |
| C07 | UC overview/group diagrams and descriptions, RP07 | User-approved under D27; four external PNG/SVG figures, flows/82-AC map; PDF layout unchecked | Actors/boundary/relationships; pre/post/main/alternative/exception and FR/BR links |
| C08 | Activity diagrams, RP08 | Report-ready: 11 named-swimlane activities, 37 PNG/SVG panels + continuous views, D30. User has checked AD under D31 | Full chosen journeys, review/replan/re-entry, relevant catalog/failure cases and guards |
| C09 | Sequence/interaction diagrams, RP08 then RP09–RP11 | [14 component views](../../report/images/component-sequences/index.md) in Chapter 3 for review. 11 system sequences retained for analysis | Review the first integration flow against the job contract, then resolve the remaining branch and payload gaps |
| C10 | Domain/class and lifecycle/state diagrams, RP08 | Draft: 9 state + 4 conceptual-domain PNG/SVG, guards/cardinality register; ready for compiled-report review under D30 | Relationships/cardinality, rules and meaningful states/transitions |
| C11 | Architecture context/container/component and rationale, RP09 | Baseline and rationale approved under [D32](../decisions/d32.md). Detailed architecture views and runtime verification are tracked separately | Responsibilities, boundaries, data flows, alternatives and requirement drivers |
| C12 | ERD/data dictionary/index/version lifecycle, RP10 | [Logical design approved under D33](../../report/research/rp10-data-api.md) | Entities/keys/attributes/constraints/query rationale, ownership/correction/stale/delete paths |
| C13 | API contracts/interactions, RP10 | [HTTP design approved under D33](../../report/research/rp10-data-api.md#3-api-theo-use-case) | UC-linked request/response/error/authorization and state effects |
| C14 | Inference/preparation/validation/plan-update design, RP11 | [Design approved under D34](../../report/research/rp11-inference.md) | Pinned contracts, sources, uncertainty/failure, feedback, justified reuse/invalidation |
| C15 | User flows/UI wireframes, RP12 | [Eterate coverage audit](../../report/research/rp12-ui-ux.md) in progress | Review UC04 end to end first, then confirm remaining branches on canvas and export report figures |
| C16 | Technology decisions, RP13 | Stack accepted and synchronized from the [handoff](../../report/research/rp13-rp16-handoff.md) | Select primary/fallback after the RP14 evaluation. Keep the report rationale and evidence current |
| C17 | Test/evaluation design, RP14 | Plan accepted. Summary synchronized, detailed case matrix still in Dot | Import case IDs and expected outcomes, then run the planned functional, quality and model checks |
| C18 | Deployment/environment/recovery and delivery plan, RP15 | Environment and recovery design accepted. The application runs on the VM and Neon under [D40](../decisions/d40.md) since 2026-12-25, while the report still describes Render Free. Restore drill pending | Complete deployment view and specify a deletion-marker source that survives restore. Retain actual deployment/recovery evidence |
| C19 | End-to-end traceability and academic audit, RP16 | Source updated with the handoff and component sequences. Design audit in progress | Trace requirements to UI, API, sequences and test cases. Complete figures, verify citations and check Prism PDF |

The RP03 context sketch does not close C07/C11. Concept tables do not close C10/C12; numbered interactions do not close C09. Headings alone close nothing.

## Per-capability tracking

From RP04 onward maintain actual traceability rows: **FR → actor/BR → UC → applicable diagram IDs → design/data/API/UI → verification cases → document review state → implementation evidence/state**. Use not-applicable only with a reason; no separate diagram is required for every trivial operation.

Documentation states: pending/draft/reviewed/revision-needed. Implementation states: not-started/partial/implemented/verified with evidence. Documentation approval never implies implemented/verified. Report incomplete delivery honestly without deleting its agreed specification/design. Update this register when artifacts actually exist and are reviewed, not merely when a milestone is announced.

RP04 artifacts: [review](../../report/research/rp04-functional-requirements.md), [canonical FR index](../requirements/functional/index.md), [current matrix](../../report/requirement-traceability.md) and [verification groups](../research/functional-verification-plan.md). D21 records functional approval; verification is not executed and later design remains open. RP05 adds [rubric](../domain/skill-catalog-and-rubric.md) and [synthetic cases](../research/rubric-calibration-cases.md); C05 semantic direction is accepted under D23; content publication/calibration remain open. C06 has [RP06 review](../../report/research/rp06-quality-requirements.md) and [measurement contract](../research/quality-measurement-contract.md), approved as baseline under D25, not executed. RP07 adds [use-case contracts](../domain/use-case-contracts.md) and [full flows](../../report/research/rp07-use-cases.md), approved under D27. D28 resumes RP08; all 35 analysis models remain ready for compiled-report review under D30.


## RP08 evidence, 2026-12-13

[Compiled-report review guide](../../report/research/rp08-diagram-review.md), [element-level coverage](../../report/research/rp08-coverage.md), [lifecycle/domain contract](../domain/rp08-model-contracts.md) and [source ledger](../references/rp08-modeling-evidence.md). C08/C09/C10 are draft, not closed: 35 generated views do not replace human review or runtime verification. All 108 UC steps and 82 FR AC have model references; 42 NFR AC keep explicit unverified obligations, including those not expressible as diagrams. Full component/data/API/UI/test/deployment design is still required in later milestones.


RP08 review update (D30): named vertical swimlanes and complete main.tex output are prepared before the user compiles on the platform. No advance per-diagram/Q1–Q4 gate; later RPs retain paired review. [Drawing standard](../governance/activity-diagram-standard.md).
