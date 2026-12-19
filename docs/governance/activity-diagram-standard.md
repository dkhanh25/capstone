---
type: "Drawing Standard"
title: "Activity diagram drawing standard — named vertical swimlanes"
description: "Named swimlanes and compiled-report review for RP08."
tags: ["RP08", "diagram-standard"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:19:58+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"D30","resource":"/docs/decisions/d30.md","title":"User drawing format and report-first RP08 review"},{"id":"UML-PARTITION","resource":"https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/ActivityPartition.html","title":"Eclipse UML2 5.5.0 ActivityPartition"},{"id":"VP-ACTIVITY","resource":"https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-activity-diagram/","title":"Visual Paradigm activity notation and swimlanes"}]
---

# Activity diagram drawing standard — named vertical swimlanes

**Selected project presentation convention under [D30](../decisions/d30.md).** Apply to the project's activity diagrams unless the user explicitly changes it. This is a reusable authoring/review standard, not a claim of conformance certification. [ActivityPartition in Eclipse UML2 5.5.0](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/ActivityPartition.html) groups activity nodes sharing a characteristic; [Visual Paradigm's Swimlane and Activity Diagram Notations sections](https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-activity-diagram/) explain responsibility partitions and control-flow notation. Those sources support UML concepts; dimensions, naming and pagination below are local choices.

## 1. Frame, names and responsibility

- Put `ADnn — <complete Vietnamese business name>` inside the top frame. For example: `AD04 — Đối sánh minh chứng và rà soát đề xuất`.
- Use vertical lanes with full headings: **Người sử dụng (A01)** or **Người vận hành bộ tiêu chí (A02)** on the left, **Nền tảng phát triển kỹ năng SWE** next, then a relevant external service when it performs an actual modeled action. Never add an empty actor lane merely because it exists somewhere in the system.
- Assign each action and control node exactly one lane in the semantic manifest. A lane expresses responsibility, not a chosen microservice, database, thread or deployment unit. Owner decisions belong in the owner lane; automated checks belong in the platform lane. Merge placement follows the responsible continuation; a merge does not perform a user operation.
- Name actions with a verb and object, in complete Vietnamese. Use `Kiểm tra quyền và phiên bản minh chứng`, not `Validate refs`; use `Lưu quyết định tách đề xuất gốc`, not `Save decision`. Keep stable technical identifiers in source/coverage, not as the only visible activity name. Do not repeat `Owner:`/`System:` inside every box once lanes identify them.

## 2. Top-to-bottom flow and UML symbols

- Read the main path downward. Short sideways handoffs between lanes are valid; return/retry edges travel in an outer gutter. Avoid diagonal paths, unnecessary bends, lines through action boxes/guard labels, and vertical flow drawn on a lane separator.
- Use distinct decision exits for the main continuation and side alternatives. Place each guard beside its own routed edge, not on an arbitrary side of the diamond; a nearby text label must not make an opposite branch look selected. Keep continuation codes separated in reserved header/footer bands when routes are close together.
- Initial: solid circle. Action: rounded rectangle. Decision: diamond with a complete question and mutually exclusive bracketed guards. Merge: a small diamond that recombines alternatives without waiting for both. Activity final: bullseye, ending that invocation.
- Use a separate merge before an action reached from alternatives; do not accidentally turn multiple incoming action edges into synchronization. Use an explicit decision when an action branches. Only draw fork/join bars for genuine parallel behavior; existing RP08 activities do not require such bars.
- Guards describe conditions, not bare unlabeled arrows. Prefer `[Có]` / `[Không]` for a precise Boolean question; name every alternative for a multi-way decision. If an error, cancellation, deletion or source-change condition overlaps another case, state precedence and preserve the exact condition. An `else` is valid only as the complement of the other guards.
- A failure branch must explain its outcome: retain permitted draft/saved work, give an actionable error, retry within bounds or terminate. Do not draw an automatic path from a failed operation into successful mutation.

## 3. Continuous view and report panels

The continuous `adnn-activity.svg/.png` shows the whole activity. The LaTeX report uses numbered `adnn-activity-p01`, `p02`, ... panels when necessary for readable A4 presentation. Every panel repeats the title, part number and identical lane headings.

Break only in whitespace: never across an action, decision, final or guard label. A labelled hollow **Cxx** circle at the bottom/top identifies the **same drawn control edge across adjacent panels**. It is a layout reference, not an initial state, decision, hidden action or new business event. Match its code within the same AD; a long return edge may traverse more than two panels. The arrowhead remains at the actual target. Repeated final glyphs are view aliases of the same terminating semantics; they do not add steps or change acceptance behavior.

Keep both representations. Do not crop away a branch to make the diagram fit. The generated layout records every node box, edge path, safe cut and crossing marker; mechanical checks require complete panel pairing and node/label preservation. Cxx continuity is a local document convention, not a normative UML symbol claim.

## 4. Rendering and editing workflow

1. Read the approved UC/BR/FR/NFR contract. Identify the activity trigger, success/alternative/error outcomes and any referenced activity.
2. Edit `report/diagrams/rp08/manifest.json`: full names, `lanes`, each node's `lane`, `primary_path`, semantic nodes/edges/guards and existing element-level `refs`. Do not derive responsibilities from model-generated prose.
3. Run the pinned documentation tools: `npm.cmd run sync` and `npm.cmd run render` in that directory. `activity.mjs` handles lanes/routing/panels; `render.mjs` emits monochrome SVG/PNG. No remote renderer or TeX compiler is required. PlantUML's [documented activity/swimlane syntax](https://plantuml.com/activity-diagram-beta#swimlanes) is an alternative investigated for this task, not a dependency that needs installing.
4. Update every report panel, caption, explanation, asset index and UC/AC trace affected by the edit, then run `npm.cmd run check`. Open overview and panel images; inspect actor assignment, reading order, labels, route collisions, boundary markers, initial/final symbols and relative image paths. Refresh the upload copy with `npm.cmd run bundle` after report/images are consistent.
5. Leave FR/NFR targets unchanged unless a separate authorized requirement decision changes them. Source/PNG checks do not establish behavior, usability or inference quality.

## 5. RP08 review route and later use

For RP08, the user reviews **the complete compiled report** on their platform. Prepare main.tex and all dependent images before that review; do not demand a prior per-diagram approval round. Review format/structure/readability, then coverage/feasibility and counterexamples. For later RPs, continue the ordinary paired milestone review unless the user changes it. Review identities and approval dates must come from actual feedback; generation alone does not supply them.

The user's visual sample is retained at [report/sources/examples/activity-swimlane-user-reference.png](../../report/sources/examples/activity-swimlane-user-reference.png) as internal layout provenance. It is not an academic reference or a business template to copy.
