---
type: "Playbook"
title: "Hand work to another contributor or app"
description: "Create a focused handoff with actual work state, evidence, blockers and the next concrete action."
tags: ["team-workflow"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-10-18T16:16:32+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User project workflow instructions"}]
---

# Hand work to another contributor or app

Use when work spans sessions, changes contributor, or needs a portable checkpoint. Do not create a handoff for every trivial completed edit.

Read [shared rules](../governance/team-rules.md) and inspect the task's current files. Use the [handoff template](../governance/templates/handoff.md) to create a short note under `docs/project/handoffs/`, or update that task's existing handoff. Preserve other contributors' work and real attribution.

Fill the [handoff shape](../governance/templates/handoff.md) with intended outcome, completed/in-progress work, changed canonical paths, checks and outputs, unresolved decisions, other contributors' overlapping work if known, and the next concrete action. Link exact sources rather than paste entire chats. Clearly mark proposed work and do not assign the next owner without agreement.

Give the next contributor a short reading route and the next action needed to resume. Keep machine-specific paths, account identities, secrets and host-only UI state out of the handoff. A local unavailable compiler or connector is a recorded limitation, not proof the project itself is broken.

Add the record to its directory index and review its links and actual work state. Put a substantive log entry in [the knowledge log](../../log.md) only when project knowledge changed; an operational checkpoint alone need not become a new product decision.
