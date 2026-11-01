---
type: "Playbook"
title: "Start or continue scoped project work"
description: "Perform a scoped implementation or design task using the actual source tree and relevant requirement context."
tags: ["team-workflow"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-10-18T16:16:32+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User project workflow instructions"}]
---

# Start or continue scoped project work

Use for implementation, fixes or concrete design work tied to the current capstone. For requirement discovery alone use [refine requirements](refine-requirements.md).

## Load focused context

Read [shared rules](../governance/team-rules.md), then follow the [project index](../project/index.md) and the relevant FR/NFR record. Open the relevant requirement and design only. Existing requirements are candidates; identify whether the request is implementation, a prototype, or a design proposal. Do not assume the stack or first supported role has been selected.

## Make the change

Inspect the actual workspace and overlapping work. State any assumption that affects the outcome and resolve only the choices needed now. Build the smallest complete requested behavior; preserve other contributors' changes. A future application may introduce its own tools and tests: discover them from source rather than inheriting an old project's commands.

## Keep the knowledge current

Record a new design decision only if a decision was actually made. Update the FR/NFR acceptance or implementation references when behavior changes. Synchronize affected domain, architecture, traceability and Vietnamese report content, or make a remaining gap visible. Use the [knowledge workflow](update-knowledge.md) for this narrow update.

## Finish or hand off

Run relevant application checks if code changed and exists. Review changed knowledge for valid metadata, links, IDs and consistent claims. Report the behavior, evidence, checks and remaining limits. If work will continue elsewhere, create a focused [handoff](handoff.md). Do not imply the whole application is implemented because a prototype or documentation check passed.
