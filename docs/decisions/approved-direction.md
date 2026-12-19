---
type: "Decision Digest"
title: "Accepted product direction and review boundaries"
description: "A reading digest of actual user decisions, separated from historical experiments and unverified results."
tags: ["handoff", "RP07"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:37:05+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D27", "resource": "/docs/decisions/d27.md", "title": "Latest user approval and pause"}]
---

# Accepted product direction and review boundaries

This digest separates the user's current decisions from historical ideas, assistant proposals and measured evidence. It summarizes, rather than replaces, individual decision records. It is internal provenance, not an academic citation.

| Current decision | Authoritative record | Practical consequence |
| --- | --- | --- |
| Personalized SWE skill development, across career stages/goals | [D15](d15.md), [D16](d16.md) | Neither an internship-only product nor a fixed role curriculum; goal/context/evidence anchor personalization. |
| A complete final-product report with incremental delivery | [D14](d14.md), [D18](d18.md) | Requirements/design/appropriate diagrams cover full agreed scope regardless of implementation progress. Old prototype 1.0/1.1 boundaries are historical. |
| Evidence-informed interpretation and editable next actions | [D17](d17.md), [D18](d18.md), [D19](d19.md) | Keep support/provenance/currentness separate; no universal skill/employability certification or automatic progress from engagement. |
| Fifteen included FRs, 82 AC; automatic import excluded | [D20](d20.md), [D21](d21.md) | Multiple independent goals, manual evidence, private criteria, owner-entered opinions, optional email and whole-account/catalog lifecycle. FR14 is not a later-sprint promise. |
| Task-depth/rubric semantics and expandable catalog | [D22](d22.md), [D23](d23.md) | Local D1–D3 task tags; four evidence-support states; one full worked criterion and 23 starter candidates. Publication and independent calibration are not completed. |
| Nine NFRs, 42 AC and reference profiles as quality baseline | [D24](d24.md), [D25](d25.md) | Targets are accepted specifications, not achieved metrics. Future implementation-driven relaxation is allowed with old/new target, failure, rationale and effects retained. |
| Twelve UC families, 108 flow steps, four views | [D26](d26.md), [D27](d27.md) | All 82 FR ACs map to numbered main/alternative/exception steps. Specification approval is not test execution. |
| Image diagrams and historical peer-review pause | [D27](d27.md) | Four RP07 PNG/SVG views replace use-case TikZ; its temporary RP08 pause is superseded by D28. |
| Resume RP08, preserve full scope and review every figure | [D28](d28.md) | Prepare activity/sequence/state/domain PNG/SVG and update main.tex without compiling. The 35 generated models and D29 choices are pending review, not accepted. |
| Existing-model inference, no model training/own model registry | [D15](d15.md), [D18](d18.md) | Architecture/provider/serving-input design remains open; a Feature Store is not selected merely by mentioning one. |
| Academic citation and reporting workflow | [D16](d16.md), [citation policy](../references/academic-reference-policy.md) | Cite inspected external knowledge near claims; internal plans/code are not scholarly authority. Edit main.tex, user compiles in Prism. |

## What is not a current commitment

D01/D03/D05/D13 are superseded explorations. D12 and old baselines contain assistant-selected historical defaults. D11's original narrow audience is superseded in that respect by D15–D16; it is not a current audience restriction. Earlier accepted operational records must be read in their later scope context, not flattened into a list of equally current decisions.

No framework, database, provider, model deployment topology, commercial price, delivery schedule, reviewer identity, benchmark score or launch date is chosen by this digest. Content publication, architecture/API/UI, real annotations/participants and runtime/deployment validation remain open. See [the peer-review handoff](../project/handoffs/rp07-peer-review.md).


RP08 review update (D30): named vertical swimlanes and complete main.tex output are prepared before the user compiles on the platform. No advance per-diagram/Q1–Q4 gate; later RPs retain paired review. [Drawing standard](../governance/activity-diagram-standard.md).


| Review/presentation update | Authority | Consequence |
| --- | --- | --- |
| Named activity swimlanes and complete-report-first review for RP08 only | [D30](d30.md) | Assistant prepares all report output and selected D29 details before platform compilation/review; later RPs retain paired review. No human approval or PDF inspection is inferred. |

The architecture baseline is approved under [D32](d32.md). RP10 takes data modeling, job persistence and API contracts forward.

The logical data and HTTP baseline is approved under [D33](d33.md). RP11 inference design is approved under [D34](d34.md). RP12 is next.
