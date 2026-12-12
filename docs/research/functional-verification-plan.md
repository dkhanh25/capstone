---
type: "Verification Plan"
title: "RP04 functional verification scenarios"
description: "Proposed condition coverage and change/failure checks; not executed tests."
tags: ["requirements", "RP04"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T17:00:18Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Approved RP03"}, {"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 scope proposal"}, {"id": "RP04R", "resource": "/docs/references/rp04-functional-evidence.md", "title": "Source basis and limits"}]
---

# RP04 functional verification scenarios

Behavior scope approved under [D21](../decisions/d21.md); this verification plan has not been executed and is not a tested release gate. Each included AC must be inspected/demonstrated/tested when detailed test cases are created at RP14; group coverage does not establish that individual tests exist or passed. The old acceptance-v1 AT groups/limits are not current authority.

| Group | FR / AC coverage | Normal and change/failure work to verify |
| --- | --- | --- |
| VF01 | FR01: FR01-AC01–AC05 | Account access/recovery, owner export/delete, foreign-owner and catalog-role denial, failed lifecycle request. |
| VF02 | FR02: FR02-AC01–AC07 | Multiple independent goals, chosen focus, optional context, revise/pause/resume/close, unsupported goal and unchanged skill on availability change. |
| VF03 | FR03: FR03-AC01–AC05 | Published and retired criteria, source/local labels, selected versus optional targets, personal versus shared criterion. |
| VF04 | FR04: FR04-AC01–AC06 | Manual save/reopen/revision, missing context, invalid input preservation, explicit selection, delete while processing and URL-not-fetched. |
| VF05 | FR05: FR05-AC01–AC05 | Valid/irrelevant spans, invalid/cross-owner IDs, malformed output, confirm/correct/reject-all, provisional state and late return. |
| VF06 | FR06: FR06-AC01–AC06 | Four support states, source/level separation, empty/conflict input, pinned snapshots, method-only rerun and dispute path. |
| VF07 | FR07: FR07-AC01–AC05 | Explained missing/partial/conflicting/observed gap, owner reordering, stale dependencies, fully supported limited result and removed source. |
| VF08 | FR08: FR08-AC01–AC06 | Manual/generated action, clarify-evidence task, edit/split/pause/reopen, unavailable source link, changed context and AI failure. |
| VF09 | FR09: FR09-AC01–AC06 | Result without new artifact, review draft preservation, evidence/method comparisons, distinct metrics, interruption and redaction. |
| VF10 | FR10: FR10-AC01–AC04 | Optional feedback, edit/delete, correct version, failed/repeated submission and plan revision without automatic skill changes. |
| VF11 | FR11: FR11-AC01–AC04 | Self/external opinions, missing attribution, conflicting artifact, edit/delete and no account/invitation/sharing side effect. |
| VF12 | FR12: FR12-AC01–AC05 | Personal condition create/version/link/archive/delete, no shared-ID collision, source-less labeling, qualified interpretation and affected outputs. |
| VF13 | FR13: FR13-AC01–AC06 | Default outbound off, selected time/timezone, in-app/email, pause/snooze/disable/delete, dedup/ambiguous delivery and authenticated return. |
| VF14 | FR14: FR14-SC01–SC03; no implementation gate | Scope inspection only: reference URLs do not imply fetch/sync; no hidden linked permissions/execution; changes require new coverage. |
| VF15 | FR15: FR15-AC01–AC06 | Draft review/publication validation, duplicate/missing fields, actual reviewer, revised/retired versions and no learner-private access. |
| VF16 | FR16: FR16-AC01–AC06 | Goal/no-goal/no-evidence/outage, restore draft, short answer attribution, skip/block/revise/pause, unchanged assessment and goal closure. |

Record actual case IDs, fixtures, expected/observed output, referenced AC, input/method/catalog revisions, tester/date and result only when the case is designed/run. Structural validation and owner-control failures are not offset by an average semantic score. Semantic labeling/dataset/metrics, usability and numerical performance targets remain RP05/RP06/RP14 work.

[Current traceability](../../report/requirement-traceability.md) · [Current FR index](../requirements/functional/index.md) · [Historical acceptance catalog](acceptance-v1.md). No user recruitment, provider call or application test was performed to author this plan.
