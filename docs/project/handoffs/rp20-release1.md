---
type: "Handoff"
title: "RP20 priority to one suggested step"
description: "Release 1 integration, validation boundary and production walkthrough."
tags: ["handoff", "RP20", "UC04", "frontend"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-30T13:54:17Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"RP20","resource":"/report/research/rp20-next-step-instruction.md","title":"Next step instruction"},{"id":"FR08","resource":"/docs/requirements/functional/fr08.md","title":"Editable plan"}]
---

# RP20 Release 1

## Task and intended outcome

A learner requests a single new step for a saved priority, reviews it and explicitly appends it to the current plan. [FR08](../../requirements/functional/fr08.md) AC01–03 and AC06 apply to this slice. See [RP20](../../../report/research/rp20-next-step-instruction.md), [plan admission](../../../contracts/assessment/README.md), [priority selection](../../../contracts/uc04/README.md) and [suggestion versions](../../../contracts/uc05-progress/README.md).

## Current state

The frontend uses the existing run, suggestion and plan revision APIs. Check the goal, priority and plan again before saving. The server checks priority and plan at write time. The suggestion list only exposes the latest version. The client rechecks the reviewed version immediately before submission. The API cannot atomically compare that version against concurrent generation or enforce uniqueness across independent clients. The same-tab recovery pointer restores the run and original plan boundary. Unsaved field edits are local to the editor.

## Changed knowledge and evidence

The desktop and mobile frame pairs use the existing assessment dialog and history view.

| Frames | Implementation and interpretation |
| --- | --- |
| 08.15 | [Findings](../../../frontend/src/features/assessments/findings.tsx) and [Planning](../../../frontend/src/features/planning/planning.tsx) restore the saved reason. Explicit request and linked manual entry share the choice area. |
| 08.17, 33.06 | [NextStep](../../../frontend/src/features/planning/next-step.tsx) uses the accepted per-step time, criterion and reason. The request, waiting, cancellation and retry controls extend the priority layout. |
| 18.07, 18.08 | [Draft](../../../frontend/src/features/planning/draft.tsx) shows a review, editable fields, undo, reason and published sources. The owner can dismiss without saving. The editor keeps the reviewed version. |
| 08.20, 34.11 | The draft blocks outdated saves and keeps edits available for review. Check the changed assessment or plan before creating a new draft. |
| 18.03 | The receipt links the saved action to practice and plan. Feedback is assigned to Release 3. |

[Stateful handlers](../../../frontend/mocks/handlers/suggestions.ts), [API tests](../../../frontend/src/features/planning/planning.test.ts) and [browser tests](../../../frontend/e2e/planning.spec.ts) cover the simulated flow. On Windows the unit suite passed 98 tests and the Chromium suite passed 81 tests after restoring the priority label and reason together. The change implements part of the existing requirement. Report traceability and final visual review remain open.

## Decisions and open questions

Use the generated client field names and nullable session override. Selecting a priority leaves inference under owner control. End-to-end authenticated production behavior and the operating provider mode require separate evidence.

## Next concrete action

Check the frontend deployment for the main merge SHA, then inspect the public entry bundle. With an authorized disposable account and inference allowance, select a current gap, save a priority, request once, edit the output, save and open practice. Reload to check persistence. Check dismissal and manual entry separately.

## Review and ownership

Review and ownership are unassigned.