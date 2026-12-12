---
type: "Source Evidence"
title: "RP07 use-case modeling evidence"
description: "Accessible modeling passages, relation semantics and source-access limitations."
tags: ["requirements", "RP07"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "ECLIPSE", "resource": "https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/UseCase.html", "title": "Eclipse UML2 UseCase 5.5.0"}, {"id": "VP", "resource": "https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-use-case-diagram/", "title": "Visual Paradigm use-case guide"}]
---

# RP07 use-case modeling evidence

Accessed 2026-12-12. Eclipse UML2 UseCase interface introduction describes an observable result of value to actors/stakeholders; subject/include/extend properties are visible in the API documentation. Visual Paradigm, introductory discussion and Use Case Relationships, distinguishes externally visible behavior from implementation detail and states that a use-case diagram summarizes actors/relations rather than step order. These passages support the representation, not this project's scope.

Local decisions: retain twelve preliminary UC family IDs, define explicit variants/branches, use associations without gratuitous include/extend and use four views of one subject. A01–A04 and all behavior derive from approved project contracts, not a modeling vendor's example. The text template, numbered flow paths and 82-AC coverage map are original project work. External sources do not validate usability or correctness of our diagrams.

The OMG UML 2.5.1 PDF and IBM documentation pages did not open through the available web reader. Search-indexed IBM passages describe include reuse and conditional extend behavior, but full pages were unavailable; neither is added as a supposedly fully inspected academic source. The report cites the accessible Eclipse/Visual Paradigm pages. No reference-example image or commercial tool workflow is copied. Original embedded TikZ is not a choice of development technology.

Security/provenance/quality claims continue to use the previously inspected OWASP, PROV-O and RP06 sources at their relevant report sections; do not attach a generic UML citation to a project privacy or performance decision.
