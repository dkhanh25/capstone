---
type: "Playbook"
title: "Elicit and refine project requirements"
description: "Refine user needs and atomic requirements with evidence, observable acceptance and report traceability."
tags: ["team-workflow"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-10-18T16:16:32+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User project workflow instructions"}]
---

# Elicit and refine project requirements

Use for problem discovery, user needs, FR/NFR changes, use cases or acceptance criteria. This playbook does not authorize implementation or fabricate research outcomes.

Read [shared rules](../governance/team-rules.md), the relevant [requirement record](../requirements/index.md), the [question register](../project/open-questions.md) and source locators. For user research, read only the relevant section of the [Vietnamese research kit](../../report/research/ke-hoach-va-bieu-mau.md).

Tie each change to a user need, observed behavior or a clearly labeled hypothesis. Clarify the trigger, expected behavior, failure/empty cases and observable acceptance. Separate hard domain constraints from AI suggestions. Do not turn a technology mention into demonstrated competence or lack of evidence into lack of ability.

Edit an existing canonical FR/NFR when its purpose is unchanged. For a new requirement, choose an unused FR/NFR ID and use the [requirement template](../governance/templates/requirement.md) in the appropriate requirement folder. Approval state remains proposed until actual approval evidence exists.

Update the [requirements overview](../requirements/overview.md), relevant use cases, [traceability](../../report/requirement-traceability.md), [Vietnamese report draft](../../report/requirement-elicitation.md) and diagram when affected. Record what remains unknown and the next evidence needed. Do not collect or contact participants unless the task authorizes it.

Update directory indexes if paths changed. Review source links, ID uniqueness and consistency across the affected records. Return the changed requirement IDs, rationale/evidence, acceptance conditions and unresolved choices.
