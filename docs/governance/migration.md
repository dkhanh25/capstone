---
type: "Migration Record"
title: "OKF migration record"
description: "OKF migration record."
tags: ["knowledge-maintenance"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-10-18T16:16:32+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "S06", "resource": "/docs/references/documentation-instructions.md", "title": "User documentation instructions"}]
---

# OKF migration record

On 2026-10-18, the flat numbered knowledge set became a repository-wide OKF v0.2 bundle. All eight topic bodies were retained, with requirements and decisions extracted into individual canonical files. Short redirects initially preserved the previous paths. Those files were retired on 2026-11-09. See [the path map](migration-map.json) for their destinations.

Fifteen FR records, eight NFR records and nine historical decision rows were preserved during extraction; D10 records this format adoption. The complete source excerpts, two original Word documents, Vietnamese report prose and LaTeX section structure remain. Markdown links and literal technical-document paths were rebased. The migration did not create completed interviews, implemented features, accepted architecture or human review events.

Use [the contribution workflow](contributing.md) for subsequent changes. Do not rerun the one-time transformation; maintain canonical files directly. The retained [source register](../references/source-map.md) describes initial scan coverage, not a fresh account-wide search performed during migration.

The initial helper tooling was subsequently removed at the user's request. Maintenance now uses prompt-based skills and direct review of the linked Markdown files.
