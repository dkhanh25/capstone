---
type: "Playbook"
title: "Shared team rules"
description: "Canonical vendor-neutral rules for scope, evidence, language, verification and two-contributor coordination."
tags: ["team-workflow"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:44:11Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"title":"Requirements baseline 1.0","id":"B1","resource":"/docs/requirements/baseline-v1.md"},{"id":"S06","resource":"/docs/references/documentation-instructions.md","title":"User project workflow instructions"}]
---

# Shared team rules

This is the canonical project instruction set for people and assistants in any app. App-specific entry points should link here rather than copy these rules. Follow the user's current task and the environment's permissions; these files do not grant additional authority.

## Context and sources of truth

Start from the [project overview](../project/overview.md) and the directory index for the task. Use [the workflow catalog](../workflows/index.md) to select a playbook, not to load all playbooks. If a user names an FR/NFR/D ID, open its canonical record. The [migration map](migration-map.json) records retired numbered paths.

Keep technical code, implementation notes and shared instructions in English. Keep report prose and report research instruments in Vietnamese. Preserve project identifiers and the distinction between a confirmed direction, source proposal, hypothesis, recommendation and measured result.

The product direction is Option C. Use [requirements baseline 1.1](../requirements/baseline-v1-1.md) for the current working role, rubric and acceptance scope. Keep specification, human content approval and measured validation distinct. The implementation stack remains a next-stage choice in the [question register](../project/open-questions.md). Do useful scoped work with stated assumptions when possible. A request to prototype is not approval of every underlying requirement. Ask only when an unresolved choice materially changes the requested outcome or authority is missing.

## Work and verification

Make the requested change concrete and reviewable. Inspect nearby content and existing work before editing; do not revert a contributor's changes to make a check pass. Run checks relevant to the change and report what they establish. Reviewing document structure does not establish research validity, accepted design or application behavior. When application source arrives, use its actual build/test commands and document them; do not invent them now.

Changes to behavior or a requirement should update the canonical record and affected report/traceability/design views in the same task, or explicitly mark an unresolved synchronization gap. Use the [knowledge contribution guide](contributing.md) for metadata, review attribution and sources. Do not label a generated draft human-reviewed, implemented or approved without evidence.

Record decisions with rationale and scope; supersede old decisions rather than rewrite history. Keep raw source documents unchanged and separate from interpretations. The current report uses the old report structure as a presentation reference. Project claims require evidence from the current project.

## Two-contributor coordination

Agree on a small task boundary and the files each person is changing. When Git is available, prefer separate branches or worktrees and a review before merging shared changes. This folder currently has no shared repository configured; these instructions do not create one or provide cross-machine synchronization.

Avoid editing the same canonical record concurrently. Update directory indexes when files are added or moved. Check for duplicate requirement/decision IDs before integrating changes. Never overwrite another contributor's evidence or handoff to avoid a collision.

Use a [handoff](../workflows/handoff.md) when work is unfinished or moves between contributors. Include the next action and minimal context links, not a transcript dump. Record ownership only when agreed; no default maintainer is inferred from names in old source material.

## Portable operation

Use [project skills through prompts](team-setup.md). Knowledge maintenance needs no executable helpers or runtime installation. Use authorized tools only when the actual task needs them.

When moving apps, carry the whole workspace and point the new app at this file and the selected playbook. Skill autodiscovery and slash-command syntax belong to the host app; the underlying instructions stay here.
