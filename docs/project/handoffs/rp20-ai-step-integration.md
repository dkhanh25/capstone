---
type: "Handoff"
title: "RP20 implementation plan for AI step suggestions"
description: "Connect UC04 priority suggestions and UC05 step adjustments to the production UI."
tags: ["handoff", "frontend", "UC04", "UC05"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-30T08:44:39Z"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"RP20","resource":"/report/research/rp20-next-step-instruction.md","title":"Next-step instruction"}]
---

# AI step suggestions from an existing priority or action

**Ready for implementation review. No product code or design changes in this checkpoint.** Resume with [the first job](#job-1--shared-request-and-result-handling). Run one job per prompt if quota is tight.

## Task and intended outcome

Enable two user-initiated requests. A learner can ask for **one new practice or clarification step** based on a current priority, or **one change to an unfinished step** including a manually created one. They can edit, ignore, request another suggestion, save or rate it. Only explicit save changes the plan.

[RP20 §8](../../../report/research/rp20-next-step-instruction.md#8-nam-đã-chốt-28122026) records the five accepted decisions. Follow [FR08](../../requirements/functional/fr08.md) AC01–03, AC05–06 and [FR10](../../requirements/functional/fr10.md) for feedback. Keep manual planning available throughout. Exclude goal-only generation, multi-step initial plans (Option B), automatic replanning, scheduling, new assessment logic and changes to evidence intake. Never manufacture a priority or placeholder action to bypass the focus requirement.

## Current state and evidence

Inspected at `d8f5644` plus local frontend work in progress. Recheck the current branch before editing. The assessment UI, mapping, mocks and browser specs may differ from the base. Preserve those edits and follow moved components.

- [Plan run contract](../../../contracts/assessment/README.md#plan-branch-for-be-23) and [suggestion integration rules](../../../contracts/uc05-progress/README.md#suggested-steps) cover both paths. Use the existing API. An older inventory note about a missing plan contract predates these artifacts.
- [RunFocusServiceImpl](../../../backend/src/main/java/com/eterate/service/impl/RunFocusServiceImpl.java) binds a goal revision, minutes and a priority or action. [SuggestionTests](../../../backend/src/test/java/com/eterate/controller/SuggestionTests.java) cover admission, source validity, feedback isolation, blocked manual steps and owner-confirmed saves. Tests were read, not executed here.
- [Findings](../../../frontend/src/features/assessments/findings.tsx) opens [Planning](../../../frontend/src/features/planning/planning.tsx). Saving a priority opens [Draft](../../../frontend/src/features/planning/draft.tsx) directly. The saved priority ID is available. A suggested reason on a gap is distinct from a generated step.
- [Plan page](../../../frontend/src/features/actions/plan-page.tsx) has sample feedback gated to mock modes. [Feedback form](../../../frontend/src/features/actions/suggestion-feedback.tsx) already handles versioned writes. The production feature call sites for plan generation, result lookup and save provenance were missing at inspection.
- [Frontend setup](../../../frontend/README.md) and [API workflow](../../frontend/fe-api.md) describe generation and mocks. Generated modules may be absent in a clean checkout. Run `pnpm generate` in `frontend` before checking types. Never hand-edit generated files.

## Figma references and design decisions

Read-only MCP inspection of the [Desktop & Mobile page](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=13-181) covered frame metadata and text layers. Links below point to observed frames. The last column describes intended reuse. Prototype wiring, visual fidelity and full copy still need visual review.

| Desktop | Mobile | Reuse |
| --- | --- | --- |
| [D08.15](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=33-64846) | [M08.15](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=33-73791) | After priority selection. Keep the saved reason and access to the current plan. |
| [D08.17](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=33-65314) | [M08.17](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=33-74005) | Draft and explicit save. Preserve the manual path. |
| [D08.20](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=33-66029) | [M08.20](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=33-74339) | Assessment changed. Refresh the basis before asking again. |
| [D33.06](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-141904) | [M33.06](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-158704) | Show basis and per-step estimate. |
| [D18.07](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-91436) | [M18.07](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-110365) | Suggestion preview and access to the basis. |
| [D18.08](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-91673) | [M18.08](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-110475) | Edit the proposed step and undo edits. |
| [D18.03](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-90496) | [M18.03](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-109933) | Saved receipt, feedback and practice shortcut. |
| [D18.01](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-90028) | [M18.01](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-109719) | Feedback confirmation separate from progress. |
| [D34.01](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-142949) | [M34.01](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-159241) | Manage a step. Proposed entry for requesting a change. |
| [D19.10](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-94014) | [M19.10](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=37-111546) | Blocked receipt. Offer help after the obstacle is saved. |
| [D35.07](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-150579) | [M35.07](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-163188) | Time change proposal. Reuse the visual pattern only. |
| [D35.08](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-150840) | [M35.08](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-163322) | Confirm the saved adjustment. |
| [D34.11](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-145569) | [M34.11](https://www.figma.com/design/pQ3bwMm358SdlFJS6AHuCw/Eterate--Copy-?node-id=38-160591) | Stale input. Preserve edits and current plan. |

Before building UI, inspect only the matching frames for the current job. Reuse existing dialogs, typography, buttons and spacing. The proposed request CTA, local pending/retry states and a complete old/new comparison need visual confirmation. Do not assume they are already designed. If design edits are requested later, extend desktop and mobile variants without overwriting approved frames.

**Resolve two differences explicitly.** Some prototype examples reveal a concrete assertion. RP20 forbids giving away the answer. Keep the task and completion criteria, omit the solution from mock data and UI examples. Frame 35.07 uses a weekly context. The API accepts a maximum duration for one step. Never convert a weekly budget to a session automatically.

## Job 1 — Shared request and result handling

Work in [planning](../../../frontend/src/features/planning/), [existing polling](../../../frontend/src/features/assessments/hooks/use-assessment-run.ts) and [MSW handlers](../../../frontend/mocks/handlers/). Verify the planning switch and reuse the request client, idempotency helper and query keys. Keep mapping and assessment results isolated. Avoid a second global store.

1. Capture the goal ID, current goal revision, focus type and ID, initial plan revision or action ETag and local request identity. Keep each response bound to that context. Disable repeat submissions while pending. Use a fresh idempotency key per deliberate generation and reuse it only for transport retries of the same payload.
2. Call `useCreateAssessmentRun` for `POST /api/v1/goals/{goalId}/inference-runs`. Example body with illustrative IDs follows.

~~~json
{
  "taskKind": "plan",
  "goalRevisionId": "<goal.revisionId>",
  "focus": { "type": "priority", "id": "<selected.priority.id>" },
  "availableMinutes": null
}
~~~

3. For adjustments use `focus: { type: 'action', id: action.id }`. Always send the minutes field. Null uses the goal session length, then 30 minutes. An override must be a positive integer. No new mandatory form. Show the resolved minutes from the accepted scope.
4. Poll the returned run ID via `useGetAssessmentRun` while pending. Respect the server deadline. On deadline offer a status refresh, never an automatic second generation. Handle cancellation through the existing cancel operation. Stop polling on terminal status, unmount or context switch. Ignore late responses. A closed preview makes no plan write.
5. On plan success, resultRefs is empty. Refetch `useListGoalSuggestions` for that goal, search by exact `runId` and follow `nextCursor` as needed. Confirm the action ID or priority gap matches. Never take the first item as a fallback. Only the latest version is listed. If superseded or missing, show refresh or request-again controls. Never silently substitute a new version.
6. Render task, output, completion condition, estimated minutes, reason, kind and published sources. For an empty source list say “Chưa có tài liệu tham khảo phù hợp.” Show savedActionId as a link to the existing step even when the version has since become stale. For stale unsaved results preserve edits, explain what changed and disable applying the obsolete proposal.
7. Keep errors local. On failure, cancellation, timeout or refusal retain the original step, manual draft and priority. Offer retry only when appropriate. On budget exhaustion offer manual work. No automatic retry loop or raw provider text.

**Exit check** — Stateful mock tests cover success on page two, delayed prior response, superseded version, invalid scope, cancellation, timeout, duplicate click and switching goals. Verify no plan mutation before explicit save. Stop for a short test report.

## Job 2 — Priority to new step (Flow A)

1. In Findings use a current gap, “Chọn làm ưu tiên”, then “Lưu ưu tiên”. Preserve the reason and refresh the latest priority after save. Keep the saved priority available even if generation is dismissed. For an existing priority reuse its current ID only after checking it against the goal. Do not use the gap ID as the priority ID.
2. Replace immediate opening of a blank draft with a compact choice “Đề xuất bước tiếp theo” and “Tự thêm bước”. Preserve the existing manual shortcut and access to the plan. No AI call on selection alone. Give the request a short explanation of the editable result.
3. Open a preview using Job 1. Prefill the existing editable step fields. Keep the reason and sources visible separately. Warn before replacing unsaved edits on regeneration. Ignoring or closing performs no acceptance call.
4. On “Thêm vào kế hoạch” use [UC04](../../../contracts/uc04/README.md) `POST /goals/{id}/plan-revisions` with priorityId, expectedPlanRevisionId (including null), edited step and suggestionVersionId from suggestion.versionId. Preserve that ID after edits. Never send this through appendManualAction. On conflict retain input and require review of the new basis before saving again.
5. Refresh plan, action list, relevant goal summaries and suggestions. Link the saved action to practice and make optional feedback available. Prevent duplicate acceptance.

**Manual stop A** — Desktop and mobile. Save an actual priority, request one suggestion, edit its output, save once and reopen the plan. Repeat with dismissal and manual creation. Confirm stale assessment recovery and that choosing a priority alone never adds an action.

## Job 3 — Existing step to proposed change (Flow B)

1. Add “Đề xuất điều chỉnh” to [step controls](../../../frontend/src/features/actions/action-card.tsx) for unfinished steps and offer it after a successful block write in [Practice](../../../frontend/src/features/actions/practice-page.tsx). Refresh the action and ETag after blocking. Completed and skipped steps are ineligible. Check existing edit restrictions for paused steps. A manual step needs no assessment or priority.
2. Ask only on click. Reuse Job 1 with the action ID and optional per-step minutes. The backend reads the stored blocker. Do not invent a free-text request field.
3. Compare current and proposed task, minutes, output and completion criteria. Show why it changed. Use adjacent columns on desktop and labeled stacked sections on mobile. Allow edits to the proposal, request again, “Giữ bước hiện tại” and “Lưu thay đổi”. Preserve focus on return.
4. Use [UC05 actions](../../../contracts/uc05-actions/README.md) `PATCH /actions/{id}` with the reviewed ETag in If-Match, changed fields and suggestionVersionId. Never append a second action. On 412 show the revised step, retain edits and require another review. Never auto-retry against a newer tag. Save must not mark the step complete, clear a blocker implicitly or revise skill.
5. Refresh action detail, plan, practice and suggestion queries. Check existing recorded results remain accessible.

**Manual stop B** — Start with a manual step without evidence, record an obstacle, ask for a 15-minute alternative, compare and keep the original. Repeat and save. Verify the same action ID, one update, unchanged history and no assessment write. Check a concurrent edit in another tab.

## Job 4 — Feedback, regression and handoff

- Bind the existing feedback form to suggestion.id, versionId and latestFeedback. Send expectedFeedbackId initially null, then the last returned ID. Support edit and withdrawal per contract. On feedback or suggestion conflict reload and distinguish the newer version. A rating never accepts, completes or changes a step.
- Scope feedback to the next version for that same gap or action. Test regeneration, unrelated focus isolation and changed versions. Replace the sample-only UI path once the production path has coverage. Keep deterministic mock fixtures independent of production.
- Test both flows with manual fallback, no sources, disabled planning, stale dependencies, offline failure, double submit and a saved suggestion reopened. Verify keyboard focus, dialog exit, mobile scrolling, readable comparison and reachable primary actions.
- From `frontend` run `pnpm typecheck`, focused `pnpm test:run src/features/planning src/features/actions src/features/assessments` and `pnpm test:e2e e2e/planning.spec.ts` after adding the two scenarios there. Run lint and relevant build checks before handoff. Report exact failures separately from skipped checks.
- Where a configured development backend is available, verify one priority and one manual action end to end. Confirm POST → poll → matching suggestion → explicit save in network traces with sensitive values removed. Label MSW, simulated backend and real provider results separately. Do not incur paid inference without authorization.

## Decisions and open questions

The four jobs are proposed implementation slices. Existing contracts cover the intended writes. No migration, contract redesign, report baseline change or new global feature flag is planned. If installed API behavior differs, record the failing request shape, response code and contract reference before widening scope. Confirm the actual comparison layout and paused-step editing policy in Jobs 2–3.

## Next concrete action

Copy this prompt into a new session with this file available on the working branch. Change the job number for each subsequent session.

> Read AGENTS.md and docs/project/handoffs/rp20-ai-step-integration.md. Implement Job 1 only against the latest workspace. Reuse existing contracts and protect unrelated edits. Run focused checks once, fix failures introduced by the change and report files changed, checks, blockers and the next manual checkpoint. Stop before the next job. No repeated browser review, Figma writes, Option B or unrelated refactors.

## Review and ownership

Owner and reviewer unassigned. The author inspected contracts, source, tests and Figma metadata. No live generation, browser verification or implementation was performed for this documentation checkpoint.
