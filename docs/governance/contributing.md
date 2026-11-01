---
type: "Playbook"
title: "Maintaining project knowledge"
description: "Maintaining project knowledge."
tags: ["knowledge-maintenance"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-10-18T16:16:32+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User documentation instructions"}]
---

# Maintaining project knowledge

Start at [the bundle index](../../index.md), then open only the topic needed for the task. The current project is Option C. The documentation request does not validate the product hypotheses or select a technology stack.

For shared working agreements use [team rules](team-rules.md); for prompt-based project skills use [team setup](team-setup.md).

## Choose the right home

| New knowledge | Where to write it | What it must connect to |
| --- | --- | --- |
| Product scope or open question | `docs/project/` | Current decision and affected requirement. |
| A decision or architectural commitment | `docs/decisions/` | Evidence, alternatives, consequences, and superseded decision if any. |
| A functional or quality requirement | `docs/requirements/functional/` or `quality/` | Stable FR/NFR ID, need, source, acceptance condition, and verification method. |
| A shared term or data contract | `docs/domain/` | Requirements and design that use it. |
| A design option or implementation design | `docs/architecture/` | Requirement, rationale, decision state, and actual implementation location when it exists. |
| Interview observation or evaluation result | `docs/research/` | Authorized anonymized source in `report/research/` and hypotheses affected. |
| Source material | `report/sources/` for Vietnamese originals/extracts; `docs/references/` for English source records | Provenance, retrieval limits, and allowed use. |
| Report prose or figure guidance | `report/` | Canonical requirement/decision and real supporting evidence. |

Do not make an archive directory the source of current truth. Retain superseded decisions for rationale; make their state visible and link to the replacement.

## Add a concept

1. Search the relevant index and stable IDs before creating a file.
2. Copy the closest [template](templates/index.md). Give the file a meaningful lowercase name; do not renumber neighboring files.
3. State the scope and the claim in the opening paragraph. Distinguish source facts, observed results, hypotheses, and recommendations.
4. Add source metadata and precise locators. If a claim depends on a particular source, use a footnote keyed to its source ID.
5. Set an owner only if the contributor has accepted responsibility. Otherwise retain `unassigned` and call out the ownership gap during review.
6. Link to related concepts in both directions where that helps discovery. Update the immediate directory's `index.md`; add the directory to its parent's index if it is new.
7. Add a concise date-grouped entry to [the log](../../log.md). Describe the knowledge change, not every spelling correction.
8. Review metadata, links, IDs and claim consistency, then request content review through the team's normal review process. No repository host or CI platform is assumed.

## Change a requirement or decision

Edit the canonical individual FR/NFR record, not an old numbered redirect. Explain the changed behavior and evidence. Review the [traceability matrix](../../report/requirement-traceability.md), [report draft](../../report/requirement-elicitation.md), affected use cases, model, design, evaluation and diagram. Update applicable views together or explicitly mark them as needing synchronization; never leave two versions silently claiming authority.

An accepted decision requires an actual user/team decision with date and scope. An implemented requirement needs an implementation reference and appropriate validation. Merely generating a document establishes neither. Keep the original requirement/decision ID; supersede an old decision rather than rewriting its past rationale.

## Review and attribution

A reviewer checks claims against sources, scope and uncertainty, then records their own review identity and actual time. Do not invent a reviewer, assign a teammate without consent, or infer human verification from the original user having chosen Option C. That selection verifies a particular decision, not every sentence in a generated document.

Meaningful edits need a new `generated` time and renewed review. Remove verification entries that no longer cover the revised content; preserve older reviews through version control/history. A structure review does not verify project claims. All migrated content starts without a `verified` claim.

## Keep context small

Open root index → directory index → relevant concept → cited source only when needed. Load the project overview and open questions for orientation; avoid loading the entire bundle or long source extracts for every task. Add a short handoff to the relevant topic when work spans contributors: what changed, evidence, unresolved issues, and the next concrete step. The handoff should point to canonical files rather than duplicate them.

## Maintain freshness and history

Recheck role definitions, external references, architecture choices and evaluation assumptions when related work changes. Use a realistic review deadline for time-sensitive facts. Deprecate obsolete concepts and provide replacement links. Existing numbered files are compatibility notes and should remain short. Raw originals remain unchanged; annotate corrections in a source record or derived concept.

Use Git review/history if the workspace becomes a repository; no Git repository or remote is currently configured here. Until then, keep dated source and decision records and use a shared versioning process agreed by contributors. No automation, hosting, account access or external messages were created by this migration.

## Review before handoff

Check that new concepts have appropriate metadata, source references and an index entry; IDs remain unique; local links resolve; and changed requirements agree with report and design views. Keep ownership and pending content review visible. Use the project skill for this review; no executable helper is required.
