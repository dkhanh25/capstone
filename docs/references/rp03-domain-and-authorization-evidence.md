---
type: "Research Source Record"
title: "RP03 actors, authorization and provenance evidence"
description: "Primary locators and limits for actor roles, resource permissions and evidence provenance."
tags: ["references", "domain", "requirements"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T16:13:29Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02 accepted; proceed to RP03"}, {"id": "AUTH", "resource": "https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html", "title": "OWASP Authorization Cheat Sheet"}, {"id": "PROV", "resource": "https://www.w3.org/TR/prov-o/", "title": "W3C PROV-O"}, {"id": "ACTOR", "resource": "https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/Actor.html", "title": "Eclipse UML2 Actor"}]
---

# RP03 actors, authorization and provenance evidence

Read 2026-12-09. Technical foundations do not establish user observations or endorse our specific business rules.

| Key | Source / locator read | Supported use | Limit |
| --- | --- | --- | --- |
| `eclipse-uml-actor` | [Eclipse UML2 Actor](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/Actor.html), interface description | Actor models a role interacting with the subject, including another system | Official implementation documentation; does not make every stakeholder an actor/account. No Eclipse technology is selected. |
| `owasp-authorization` | [OWASP Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html), least privilege, deny by default, validate every request | Basis for explicit resource/action permissions and ownership checks | Our learner/catalog-operator matrix is a project proposal; no access-control technology or private staff browsing is implied. |
| `w3c-prov-o` | [W3C PROV-O](https://www.w3.org/TR/prov-o/), §3.1 Starting Point Terms and entity/activity/agent attribution/derivation relations | Distinguishes input/output, transformation and responsibility conceptually | Does not require RDF/OWL/knowledge graph or establish that attributed evidence is true. |

The [OMG UML 2.5.1 landing page](https://www.omg.org/spec/UML/2.5.1) was accessible, but its PDF link was not accessible in this tool. No specific normative clause is claimed read. Use the inspected Eclipse description for the narrow actor meaning. The RP03 diagram is a context/interaction sketch, not a complete UML use-case or architecture diagram.

## Project interpretations requiring review

- Learner owns private records; catalog maintenance grants no private-evidence access: permission proposal informed by OWASP.
- Model suggestions cannot change permissions, publish criteria or certify ability: project responsibility boundary.
- Evidence revisions, reviewed mappings, interpretations and plan changes are distinct: project interpretation inspired by provenance concepts; physical schema/retention remain later work.
- Missing evidence, app activity and skill are different observations: accepted product interpretation with conceptual foundations retained in [RP00](rp00-personalization-evidence.md) and [RP01](rp01-context-and-continuity-evidence.md), not a new proficiency scale.
- Permission rules and lifecycle details remain proposed at RP03 and need AC refinement at RP04–RP06. Sources do not approve them.

The sample is an internal structure reference; the completeness register is an internal planning mechanism under D18. Neither belongs in the report bibliography as evidence of academic validity.
