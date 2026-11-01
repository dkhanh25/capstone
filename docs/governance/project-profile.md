---
type: "Playbook"
title: "Project knowledge profile"
description: "Project knowledge profile."
tags: ["knowledge-maintenance"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:44:11Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"title":"Requirements baseline 1.0","id":"B1","resource":"/docs/requirements/baseline-v1.md"},{"id":"OKF","resource":"https://github.com/GoogleCloudPlatform/open-knowledge-format/blob/main/SPEC.md","title":"Open Knowledge Format v0.2 specification"},{"id":"S06","resource":"/docs/references/documentation-instructions.md","title":"User documentation instructions"}]
---

# Project knowledge profile

This repository is one OKF v0.2 bundle, rooted at [the repository index](../../index.md). English technical concepts live in `docs/`; Vietnamese report drafts and source extracts remain in `report/`. The LaTeX skeleton and binary originals are assets linked from concepts, not Markdown concepts themselves. The separate `.agents/` interface tree uses the open Agent Skills schema and is distinct from the OKF knowledge documents. A pure OKF distribution omits `.agents/`, while a working-project distribution includes both trees.

## Upstream basis

Use typed YAML frontmatter on concept files, standard Markdown links, and the reserved `index.md` and `log.md` roles. Metadata records provenance and production separately from verification. This profile follows the upstream specification.[^OKF]

## Local conventions

These conventions are project choices rather than extra claims about OKF:

| Field | Project use |
| --- | --- |
| `type`, `title`, `description`, `tags` | Describe a file so contributors can select the right context. |
| `status` | Start new content as `draft`; keep deprecated content only to preserve history/links. |
| `generated` | Actual authoring actor and time of the meaningful edit. |
| `sources` | Concrete original or source record; use stable source keys and locators. |
| `verified` | Omit until an actual content review occurred. A formatting check is not a factual review. |
| `stale_after` | Add when a specific review deadline makes sense; review is not automatic approval. |
| `x-owners` | Accountable maintainers. `unassigned` explicitly signals that nobody has accepted ownership. |
| `x-review-state` | `pending`, `changes-requested`, or `reviewed`; workflow state, not an upstream trust tier. |
| `x-evidence-state` | `confirmed-direction`, `source-proposal`, `proposed`, `hypothesis`, `historical`, `unknown`, or `mixed`. |
| `x-project-id` | Stable requirement/decision identity such as FR05 or D06, independent of file relocation. |
| `x-requirement-state` | `proposed`, `accepted`, `implemented`, or `retired`; separate from document lifecycle. |
| `x-specification-state` | `baselined` means a complete working specification, independent of human approval, research validation or implementation. |
| `x-baseline-version` | Version of the working contract, initially `1.0`; changes require rationale and synchronized views. |
| `x-release-scope` | `mvp` or `deferred`; deferred records are not gates for the current release. |
| `x-decision-state` | `proposed`, `accepted`, `rejected`, or `superseded`; separate from document lifecycle. |
| `x-priority` | Priority under the stated working baseline (M/S/L); scope does not imply human approval or implementation. |
| `x-replaced-by` | Bundle-root path to a replacement when the old path remains as a redirect. |

The file path identifies the OKF concept. A project ID is a local continuity aid, not an alternative OKF identity. Preserve both correctly when moving content.

## File formatting for this repository

Frontmatter uses one top-level field per line. Values use JSON syntax, which is also valid YAML flow syntax: quoted strings, arrays, mappings, numbers, and booleans. This predictable style is human-editable and readable by standard YAML consumers. Contributors and assistants maintain it directly; there is no custom validation runtime.

Root `index.md` declares only `okf_version: "0.2"`. Other indexes and `log.md` files have no frontmatter. Templates are real typed concepts; their example metadata is in a code fence. Timestamps include a timezone. Dates such as `x-decision-date` are explicitly calendar dates, not timestamp fields.

## Bundle navigation and growth

- [Project](../project/index.md): current scope and questions.
- [Decisions](../decisions/index.md): one record per decision, plus historical interpretation.
- [Requirements](../requirements/index.md): one file per FR/NFR, linked to needs and use cases.
- [Domain](../domain/index.md): shared language and data concepts.
- [Architecture](../architecture/index.md): options first; accepted designs only after a recorded decision.
- [Research](../research/index.md): planned evaluation; future observations become individual research records.
- [References](../references/index.md): provenance and source boundaries.
- [Report](../../report/index.md): Vietnamese presentation and evidence.

Keep one independently reviewable topic per file. Split a file when different contributors need to maintain separate subjects or readers repeatedly need only a small part. Roughly 800 words is a review prompt, not an artificial limit. Source transcripts and report chapters may be longer; indexes should keep those out of routine context.

[^OKF]: Open Knowledge Format v0.2, official specification; checked 2026-10-18.
