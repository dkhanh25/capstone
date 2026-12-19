---
type: "Evidence Ledger"
title: "RP08 inspected UML modeling sources"
description: "RP08 analysis models and traceable per-diagram review."
tags: ["RP08", "analysis-models"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:19:58+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D28", "resource": "/docs/decisions/d28.md", "title": "User resumes full RP08 analysis and per-diagram review"}, {"id": "RP07", "resource": "/report/research/rp07-use-cases.md", "title": "Approved use-case flows"}, {"id": "MODEL", "resource": "/report/diagrams/rp08/manifest.json", "title": "Editable analysis model"}]
---

# RP08 inspected UML modeling sources

Read on **2026-12-13**. These sources support notation and view purpose. The product's states, policies and numerical targets come from project requirements; external UML documentation does not validate them. No source here is an empirical product evaluation or a claim of UML tool certification. Internal decisions, plans and personal code are not bibliography entries.

| ID / author / source | Inspected locator / version | Supported claim and use | Boundary |
| --- | --- | --- | --- |
| UML-ACT — Eclipse Foundation, [Activity](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/Activity.html) | UML2 5.5.0; Activity intro; nodes, edges and partitions | Activity coordinates actions through control/object flows; partitions are optional. Used for the activity views. | API-level UML metamodel documentation, not a substitute for the full normative specification or business validation. |
| UML-INT — Eclipse Foundation, [Interaction](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/Interaction.html) | UML2 5.5.0; Interaction intro; lifelines/messages/fragments | An interaction describes information exchange through lifelines and messages. Used for the sequence views. | API-level UML metamodel documentation, not a substitute for the full normative specification or business validation. |
| UML-TRANS — Eclipse Foundation, [Transition](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/Transition.html) | UML2 5.5.0; Transition intro; source, target, guard and effect | Transitions have source/target vertices and event/guard/effect semantics. Used for the state views. | API-level UML metamodel documentation, not a substitute for the full normative specification or business validation. |
| UML-ASSOC — Eclipse Foundation, [Association](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/Association.html) | UML2 5.5.0; Association intro; member ends and types | Associations describe typed object links; member ends support relationship modeling. Used for the domain views. | API-level UML metamodel documentation, not a substitute for the full normative specification or business validation. |
| VP-ACTIVITY — Visual Paradigm, [What is a activity diagram?](https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-activity-diagram/) | Web guide; What is an activity diagram; symbols and swimlanes | Actions, decisions/merges and activity finals; workflow purpose. | Explanatory vendor guide; neither its examples nor architecture are imported. |
| VP-SEQUENCE — Visual Paradigm, [What is a sequence diagram?](https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-sequence-diagram/) | Web guide; What is a sequence diagram; lifelines, messages, interaction fragments and system sequence diagram | System-level interaction view, temporal order, alt/opt and interaction references. | Explanatory vendor guide; neither its examples nor architecture are imported. |
| VP-STATE — Visual Paradigm, [What is a state-machine diagram?](https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-state-machine-diagram/) | Web guide; What is a state machine diagram; state/transition notation | Lifecycle view; events, guards, actions and composite states. | Explanatory vendor guide; neither its examples nor architecture are imported. |
| VP-DOMAIN — Visual Paradigm, [What is a class diagram?](https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-class-diagram/) | Web guide; What is a class diagram; conceptual perspective, associations and multiplicity | Conceptual business classes and relationship multiplicities without committing to database design. | Explanatory vendor guide; neither its examples nor architecture are imported. |

## Claim-to-report placement

Activity subsection cites UML-ACT + VP-ACTIVITY; sequence cites UML-INT + VP-SEQUENCE; state cites UML-TRANS + VP-STATE; domain cites UML-ASSOC + VP-DOMAIN. Each citation supports the nearby notation explanation. Figure-specific behavior is explicitly the team's proposed model derived from approved requirements. All eight bibliography entries are actually cited.

## Operational rendering evidence

[Viz.js API](https://viz-js.com/api/) was inspected for local Graphviz WASM rendering; [resvg-js](https://github.com/thx/resvg-js) for SVG-to-PNG rendering. Exact npm package versions are pinned in the renderer package and lockfile: @viz-js/viz 3.32.0 and @resvg/resvg-js 2.6.2. These are documentation tools, not selected application technologies; no report bibliography claim depends on them. Diagram rendering is not LaTeX compilation or a runtime/model test.

## Named-swimlane update, 2026-12-13

- **UML-PARTITION — Eclipse Foundation:** [ActivityPartition, UML2 5.5.0](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/ActivityPartition.html), introduction at class description and getNodes/getRepresents/getEdges. Read directly: partition groups nodes with a shared characteristic; use to explain responsibility lanes, not infrastructure boundaries. Added as an actually cited report bibliography item.
- **VP-ACTIVITY re-read:** [What is Activity Diagram?](https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-activity-diagram/), Swimlane / Activity Diagram Notations; supports lane responsibility, decisions/merges and start/end notation. The source does not mandate the project's font, dimensions, title style or multi-panel convention.
- **PlantUML rendering option:** [Activity diagram](https://plantuml.com/activity-diagram-beta), introductory top-to-bottom description, conditional/loop examples and Swimlanes section (pipe-delimited names and aliases). Read as operational rendering evidence. Compared with existing Graphviz layout and explicit SVG; not installed and not selected as an application technology or scholarly product-validity claim.
- The attempted uml-diagrams.org partition/control pages were not accessible through the reading tool and are **not** cited as inspected evidence. The user-provided payment sample supplies layout preference only; no payment semantics or academic validity is imported.

The reusable [activity drawing standard](../governance/activity-diagram-standard.md) distinguishes sourced UML concepts from local naming/routing/pagination decisions. [D30](../decisions/d30.md) records the RP08-only compiled-review workflow.
