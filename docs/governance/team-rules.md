---
type: "Playbook"
title: "Shared team rules"
description: "Canonical vendor-neutral rules for scope, evidence, language, verification and two-contributor coordination."
tags: ["team-workflow"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:19:58+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Explicit RP03 approval"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/B approved and full design documentation required"}, {"id": "D17", "resource": "/docs/decisions/d17.md", "title": "RP01 approved and RP02 feasibility requested"}, {"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 review and source-only reporting workflow"}, {"id": "D15", "resource": "/docs/decisions/d15.md", "title": "RP00 audience, goal and personalization direction"}, {"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"title": "Requirements baseline 1.0", "id": "B1", "resource": "/docs/requirements/baseline-v1.md"}, {"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User project workflow instructions"}]
---

# Shared team rules

This is the canonical project instruction set for people and assistants in any app. App-specific entry points should link here rather than copy these rules. Follow the user's current task and the environment's permissions; these files do not grant additional authority.

## Context and sources of truth

Start from the [project overview](../project/overview.md) and the directory index for the task. Use [the workflow catalog](../workflows/index.md) to select a playbook, not to load all playbooks. If a user names an FR/NFR/D ID, open its canonical record. The [migration map](migration-map.json) records retired numbered paths.

Keep technical code, implementation notes and shared instructions in English. Keep report prose and report research instruments in Vietnamese. Preserve project identifiers and the distinction between a confirmed direction, source proposal, hypothesis, recommendation and measured result.

The product direction is Option C. [D15](../decisions/d15.md) defines the current audience/goal direction: personalized Software Engineering skill development. [D16](../decisions/d16.md) accepts RP00 with domain-only framing; [D17](../decisions/d17.md) accepts RP01; [D18](../decisions/d18.md) accepts RP02/direction B; [D19](../decisions/d19.md) accepts RP03 actors/permissions/terms/rules; [D21](../decisions/d21.md) accepts [RP04](../../report/research/rp04-functional-requirements.md): fifteen included FR, 82 AC and FR14 excluded; D20 preserves the reviewed choices. [D23](../decisions/d23.md) accepts [RP05](../../report/research/rp05-catalog-rubric.md) semantic direction, not independent calibration or catalog publication. [D25](../decisions/d25.md) accepts RP06 as the quality baseline (nine NFRs/42 AC and measurement profiles), allowing later implementation-driven relaxation with original/revised conditions, failure and rationale retained. [D27](../decisions/d27.md) accepts RP07; external use-case images replace its TikZ figures. [D28](../decisions/d28.md) supersedes the temporary pause and resumes full RP08 activity/sequence/state/domain coverage. [D30](../decisions/d30.md) standardizes activity views using [named vertical swimlanes](activity-diagram-standard.md) and changes RP08 alone to complete-report review after platform compilation. Prepare all 35 logical views and D29-selected details in main.tex before that review; no advance per-diagram approval gate remains. Later RPs retain ordinary paired review. Generation is not human approval, implementation or measured validation. Old baselines/AT counts/quotas remain historical; functional/quality approval establishes specification, not implementation or achieved metrics. Complete requirements, design and appropriate diagrams must cover all team commitments independent of implementation progress; maintain [the coverage register](../project/report-completeness.md). [D14](../decisions/d14.md) supersedes the prototype-as-final-scope interpretation: prepare one complete report for the agreed final product; use sprints only for delivery slices. Follow [the report preparation roadmap](../project/report-roadmap.md) and [execution plan](../../report/execution-plan.md) to review complete scope and decisions before implementation. The old 1.0/1.1 baselines are historical working inputs, not the final report boundary. Keep specification, human approval and measured validation distinct. Internal records and personal code are not academic references; apply [the citation policy](../references/academic-reference-policy.md). Do useful scoped work with stated assumptions; ask only when an unresolved choice materially changes the outcome or authority is missing.

## Work and verification

The user approved the RP09 architecture baseline under [D32](../decisions/d32.md). RP10 is approved under [D33](../decisions/d33.md). RP11 inference design is approved under [D34](../decisions/d34.md). RP12 is next. Apply [D31](../decisions/d31.md) at architecture and dependency sign-off to resume component sequence work. The RP08 activity diagrams have been checked by the user.

Make the requested change concrete and reviewable. Inspect nearby content and existing work before editing; do not revert a contributor's changes to make a check pass. Run checks relevant to the change and report what they establish. Under D16, edit report/main.tex and check source consistency only: do not compile LaTeX, render the report or install/fetch a TeX toolchain. The user compiles in Prism. List any added external images by descriptive path for upload; embedded TikZ needs no separate upload. Reviewing document structure does not establish research validity, accepted design or application behavior. When application source arrives, use its actual build/test commands and document them; do not invent them now.

Changes to behavior or a requirement should update the canonical record and affected report/traceability/design views in the same task, or explicitly mark an unresolved synchronization gap. Use the [knowledge contribution guide](contributing.md) for metadata, review attribution and sources. Do not label a generated draft human-reviewed, implemented or approved without evidence.

Record decisions with rationale and scope; supersede old decisions rather than rewrite history. Keep raw source documents unchanged and separate from interpretations. The current report uses the old report structure as a presentation reference. Project claims require evidence from the current project.

## Two-contributor coordination

Agree on a small task boundary and the files each person is changing. When Git is available, prefer separate branches or worktrees and a review before merging shared changes. The user selected git@github.com:dkhanh25/capstone.git for this documentation checkpoint. Verify remote branch/commit before claiming publication; local files alone do not establish cross-machine synchronization.

Avoid editing the same canonical record concurrently. Update directory indexes when files are added or moved. Check for duplicate requirement/decision IDs before integrating changes. Never overwrite another contributor's evidence or handoff to avoid a collision.

Use a [handoff](../workflows/handoff.md) when work is unfinished or moves between contributors. Include the next action and minimal context links, not a transcript dump. Record ownership only when agreed; no default maintainer is inferred from names in old source material.

## Portable operation

Use [project skills through prompts](team-setup.md). Knowledge maintenance needs no executable helpers or runtime installation. Use authorized tools only when the actual task needs them.

When moving apps, carry the whole workspace and point the new app at this file and the selected playbook. Skill autodiscovery and slash-command syntax belong to the host app; the underlying instructions stay here.
