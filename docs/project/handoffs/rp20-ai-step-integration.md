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

**Delivery plan only.** Each release ends with a usable production flow. The release instructions supersede the old per-job stops. Start from the latest origin/main, read this document from the docs branch and keep implementation on a separate feature branch.

Release plan updated 2026-12-30 by Codex.

## Release boundaries

| Release | Ship together | User-visible result |
| --- | --- | --- |
| R1 | Jobs 1 + 2, Flow A tests and release checks below | Current priority → request one step → review/edit → save once → practice |
| R2 | Job 3 and Flow B tests on top of R1 | Compare an unfinished step with a proposed change and explicitly apply or keep |
| R3 | Job 4 on top of R2 | Rate, revise or withdraw feedback and request another version for the same focus |

In R1 ship error retry and stale-result recovery. Defer feedback controls, deliberate regeneration of a successful suggestion and action adjustment to their releases. Keep manual creation working even with AI unavailable. Never expose an inert control or sample feedback in production. No stop between Jobs 1 and 2.

## Task and intended outcome

Enable two user-initiated requests. A learner can ask for **one new practice or clarification step** based on a current priority, or **one change to an unfinished step** including a manually created one. They can edit, ignore, request another suggestion, save or rate it. Only explicit save changes the plan.

[RP20 §8](../../../report/research/rp20-next-step-instruction.md#8-nam-đã-chốt-28122026) records the five accepted decisions. Follow [FR08](../../requirements/functional/fr08.md) AC01–03, AC05–06 and [FR10](../../requirements/functional/fr10.md) for feedback. Keep manual planning available throughout. Exclude goal-only generation, multi-step initial plans (Option B), automatic replanning, scheduling, new assessment logic and changes to evidence intake. Never manufacture a priority or placeholder action to bypass the focus requirement.

## Current state and evidence

Initial inspection at `d8f5644`. R1 entry points and deployment workflows rechecked on main at `ff7b007`. That revision includes the evidence dialog and findings changes. Do not build from the older documentation branch or revert those improvements. Check current paths and preserve unrelated edits.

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

### Required design workflow

Before writing visible UI, use the connected Figma MCP with the exact D and M links above. For R1 inspect both variants of all eight pairs in the R1 rows below. Use get_design_context and get_screenshot for the target frames. Prefer scoped child nodes if a response is too large. Avoid a whole-file scan. Record frame → actual component → interaction → deviations in the release report. Reuse captures within the session. Do not modify Figma.

| Release / frame pairs | React surface | Trigger and expected behavior |
| --- | --- | --- |
| R1 · 08.15 | assessments/findings.tsx → planning/planning.tsx | Priority saved or restored. Offer one explicit request and a manual alternative. No automatic inference. |
| R1 · 08.17, 33.06 | planning/draft.tsx and shared preview | Show the reviewed basis, reason, estimated duration and draft status. No write on open. |
| R1 · 18.07, 18.08 | Suggestion preview → existing draft form | Match the run, review and edit fields. Keep the original version ID through edits. |
| R1 · 18.03 | Save receipt → plan or practice | Use the returned action, prevent duplicate append. Omit the R3 feedback area for now. |
| R1 · 08.20, 34.11 | Findings, preview and draft recovery | Refresh changed basis, retain unsaved input and block stale acceptance. |
| R2 · 34.01, 19.10 | action-card.tsx and practice-page.tsx | Explicit action request after selection or a successful block. |
| R2 · 35.07, 35.08, 34.11 | Comparison and edit confirmation | Show both versions, PATCH once or keep the original. |
| R3 · 18.03, 18.01 | suggestion-feedback.tsx | Bind versioned feedback and regeneration to the correct focus. |

**Visual acceptance.** Follow the frame hierarchy, type scale, spacing, alignment, icons, button order and responsive container patterns using Eterate tokens. Keep one main action per stage. Use the existing dialog or sheet shell. Avoid nested dialogs. Return focus to the trigger on close. Check both reference viewports plus 360 px width with long Vietnamese text, keyboard navigation, scrolling and unobscured actions. No clipped text, horizontal overflow, repeated goal picker, placeholder IDs or raw API errors.

**Missing states.** The request CTA, local loading, retry and full comparison are proposed extensions where the references do not cover them. Follow the closest component in the same flow and record the assumption. If access fails, check another authorized connection or user-provided exports. Continue independent logic and tests. Flag any unverified visual work before release and never claim design parity without evidence.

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

**Exit check** — Stateful mock tests cover success on page two, delayed prior response, superseded version, invalid scope, cancellation, timeout, duplicate click and switching goals. Verify no plan mutation before explicit save. Continue directly to Job 2.

## Job 2 — Priority to new step (Flow A)

1. In Findings use a current gap, “Chọn làm ưu tiên”, then “Lưu ưu tiên”. Preserve the reason and refresh the latest priority after save. Keep the saved priority available even if generation is dismissed. For an existing priority reuse its current ID only after checking it against the goal. Do not use the gap ID as the priority ID.
2. Replace immediate opening of a blank draft with a compact choice “Đề xuất bước tiếp theo” and “Tự thêm bước”. Preserve the existing manual shortcut and access to the plan. No AI call on selection alone. Give the request a short explanation of the editable result.
3. Open a preview using Job 1. Prefill the existing editable step fields. Keep the reason and sources visible separately. Preserve unsaved edits during recovery. In R3 warn before replacing them on regeneration. Ignoring or closing performs no acceptance call.
4. On “Thêm vào kế hoạch” use [UC04](../../../contracts/uc04/README.md) `POST /goals/{id}/plan-revisions` with priorityId, expectedPlanRevisionId (including null), edited step and suggestionVersionId from suggestion.versionId. Preserve that ID after edits. Never send this through appendManualAction. On conflict retain input and require review of the new basis before saving again.
5. Refresh plan, action list, relevant goal summaries and suggestions. Link the saved action to practice. Feedback ships in R3. Prevent duplicate acceptance.

**R1 owner walkthrough after deployment** — Desktop and mobile. Save an actual priority, request one suggestion, edit its output, save once and reopen the plan. Repeat with dismissal and manual creation. Confirm stale assessment recovery and that choosing a priority alone never adds an action.

## Job 3 — Existing step to proposed change (Flow B)

1. Add “Đề xuất điều chỉnh” to [step controls](../../../frontend/src/features/actions/action-card.tsx) for unfinished steps and offer it after a successful block write in [Practice](../../../frontend/src/features/actions/practice-page.tsx). Refresh the action and ETag after blocking. Completed and skipped steps are ineligible. Check existing edit restrictions for paused steps. A manual step needs no assessment or priority.
2. Ask only on click. Reuse Job 1 with the action ID and optional per-step minutes. The backend reads the stored blocker. Do not invent a free-text request field.
3. Compare current and proposed task, minutes, output and completion criteria. Show why it changed. Use adjacent columns on desktop and labeled stacked sections on mobile. Allow edits to the proposal, request again, “Giữ bước hiện tại” and “Lưu thay đổi”. Preserve focus on return.
4. Use [UC05 actions](../../../contracts/uc05-actions/README.md) `PATCH /actions/{id}` with the reviewed ETag in If-Match, changed fields and suggestionVersionId. Never append a second action. On 412 show the revised step, retain edits and require another review. Never auto-retry against a newer tag. Save must not mark the step complete, clear a blocker implicitly or revise skill.
5. Refresh action detail, plan, practice and suggestion queries. Check existing recorded results remain accessible.

**R2 owner walkthrough after deployment** — Start with a manual step without evidence, record an obstacle, ask for a 15-minute alternative, compare and keep the original. Repeat and save. Verify the same action ID, one update, unchanged history and no assessment write. Check a concurrent edit in another tab.

## Job 4 — Feedback, regression and handoff

- Bind the existing feedback form to suggestion.id, versionId and latestFeedback. Send expectedFeedbackId initially null, then the last returned ID. Support edit and withdrawal per contract. On feedback or suggestion conflict reload and distinguish the newer version. A rating never accepts, completes or changes a step.
- Scope feedback to the next version for that same gap or action. Test regeneration, unrelated focus isolation and changed versions. Replace the sample-only UI path once the production path has coverage. Keep deterministic mock fixtures independent of production.
- Test both flows with manual fallback, no sources, disabled planning, stale dependencies, offline failure, double submit and a saved suggestion reopened. Verify keyboard focus, dialog exit, mobile scrolling, readable comparison and reachable primary actions.
- From `frontend` run `pnpm typecheck`, focused `pnpm test:run src/features/planning src/features/actions src/features/assessments` and `pnpm test:e2e e2e/planning.spec.ts` after adding the two scenarios there. Run lint and relevant build checks before handoff. Report exact failures separately from skipped checks.
- Where a configured development backend is available, verify one priority and one manual action end to end. Confirm POST → poll → matching suggestion → explicit save in network traces with sensitive values removed. Label MSW, simulated backend and real provider results separately. Do not incur paid inference without authorization.

## R1 verification and release procedure

1. **Preflight.** Fetch origin/main and the docs ref. Use a clean implementation worktree if needed. Inspect [CI](../../../.github/workflows/frontend.yml), [deployment](../../../.github/workflows/deploy-frontend.yml) and [operations](../../../deploy/README.md). Verify the target environment, the deployed backend supports BE-23 plan runs, list and linked saves, and planning is enabled. Check the configured provider mode without exposing secrets. Do not enable paid models or change deployment variables implicitly. Report unknowns separately from failures.
2. **Automate the vertical flow now.** Extend [planning.spec.ts](../../../frontend/e2e/planning.spec.ts) and relevant findings tests with stateful MSW. Start at a current assessment gap. Save priority, request once, verify the run-specific preview, edit and save, reload and open the same practice step. Assert the exact focus, nullable minutes, expected revision and suggestion version in the writes. Assert zero writes to the plan before acceptance and one append after double click. Cover re-entry after a page reload using server state, dismiss, manual fallback, stale assessment, plan conflict, missing sources, failed run and narrow mobile layout. Protect existing mapping and assessment navigation. If the server lacks a required re-entry field, document the gap and keep a safe re-selection path.
3. **Check the build.** Follow current CI from frontend with the pinned Node and pnpm, frozen install, generation, typecheck, lint, tests, build, Storybook build and Playwright. Run focused tests while developing and use CI for the full suite. Fix regressions. Record skipped checks. A production build under MSW does not verify the deployed backend.
4. **Ship only the requested release.** When explicitly authorized to deploy, commit only scoped changes, push the feature branch, open a PR against main and wait for required checks and reviews. Merge through repository policy. Never bypass protections. Verify the resulting main SHA and monitor Deploy frontend through test, image and deploy. A feature branch push or a skipped deploy job is insufficient. Check DEPLOY_WEB_ENABLED and the served release identity. Do not deploy a backend change as a workaround.
5. **Smoke test.** Use a fresh tab and an authorized disposable test account and goal. Confirm the frontend loads and a real backend request succeeds. Follow the R1 owner walkthrough above once if credentials and inference authorization permit. Verify persisted edited content, link to practice and unchanged assessment after reload. Do not use personal evidence, log tokens or mutate unrelated data. If blocked, report exactly which checks remain. Separate deployed, backend verified and live AI verified in the final status.
6. **Recovery.** Record the previous web release before deploying. For a confirmed release-breaking regression follow the authorized rollback procedure in operations using rollback-web, verify service recovery and report the failed SHA. A web rollback cannot undo saved actions. Never delete user data. If permissions are missing, stop at the affected gate and report the required operator action.
7. **Handoff.** Return PR, commit, workflow and verified production URL, test results, design deviations and a short owner checklist. Stop before R2. Apply the same release discipline to R2 and R3 with their respective acceptance paths.

## Next concrete action

> Read AGENTS.md and this plan from origin/docs/rp20-ai-step-integration. Implement R1 end to end from the latest main, including the mandatory Figma workflow, both jobs, regression checks and the R1 release procedure. Use only the deployment permissions explicitly given in the current request. Stop before R2.

## Review and ownership

Owner and reviewer unassigned. The author inspected contracts, source, tests and Figma metadata. No live generation, browser verification or implementation was performed for this documentation checkpoint.
