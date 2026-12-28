# Frontend and backend verification

## Why CI caught the README formatting regression

The change at `47c1e22` updated the production defaults and edited the feature matrix in
`frontend/README.md`. The pre-commit hook called lint-staged, whose extension list skipped Markdown.
CI called `pnpm lint` after checkout and generation. Its Biome command scanned the entire frontend.
The table separator widths failed formatting. Revision `172e3e6` fixed the table. The failure was
reproduced locally with the earlier README and the same Biome configuration.

Run from the repository root with the Node and pnpm versions pinned in [the frontend guide](README.md).

```sh
git config --get core.hooksPath
cd frontend
git show 47c1e22:frontend/README.md | pnpm exec biome check --stdin-file-path=README.md
pnpm lint
pnpm check
```

The historical input should fail formatting. The current checkout should pass. After installation,
expect `frontend/.husky/_` as the hook path unless a contributor uses another hooks manager.
The pre-commit hook now formats staged Markdown alongside code. The pre-push hook runs
`pnpm lint` on the full frontend working tree, including unstaged edits. CI checks the pushed
commit in a clean environment. A local hook can be bypassed or absent, so CI keeps its own check.
For a local release rehearsal, run `pnpm check`, `pnpm build`, `pnpm build-storybook` and
`pnpm test:e2e`. Playwright uses a mock API in this suite.

### Local reproduction

In a disposable Git repository with the pinned formatter, the original README made the new
pre-push hook exit 1 with one error at `README.md format`. Running the pre-commit hook on
the staged file corrected the table. The next pre-push exited 0. To verify your installation
from the repository root after installing dependencies, run `git hook run pre-push`.

The local hook was also exercised against this checkout. It caught the newly added API comparison
table before push. Formatting the Markdown file and rerunning the hook verified the fix.

## Browser test with Spring and PostgreSQL

Use a disposable local database, loopback API, local test inbox and the fake assessment adapter.
The test submits a run, selects a priority and appends a plan step. Use a fresh goal each time. Keep credentials in the local process and clear them after the test.
The fixture follows [FirstSliceTests](../backend/src/test/java/com/eterate/FirstSliceTests.java)
and [TestCriteria](../backend/src/test/java/com/eterate/support/TestCriteria.java).

1. Start the local API with its worker and PostgreSQL 17. Seed the shared published test version
   from the UC07 catalog fixture by calling `TestCriteria.createPublishedVersion()` in a local test context. Use a verified disposable learner account.
2. Create a goal with the published version as its only target. Add one practice evidence item
   about a range check. The fake model leaves condition R3 open.
3. From `frontend`, run `pnpm build`, then `pnpm preview` with `API_TARGET` pointing to
   the local Spring server. The preview listens at `http://127.0.0.1:4173`.
4. In another local terminal, set `LIVE_EMAIL`, `LIVE_PASSWORD` and `LIVE_GOAL_ID` in the
   process environment. Run `node scripts/live-assessment.mjs`. Set `LIVE_BROWSER=chrome`
   to use installed Chrome. The script otherwise uses Playwright Chromium.

The browser test uses a 390 × 844 viewport. It checks sign-in, evidence selection, the accepted
scope, a replay with the original idempotency key, assessment completion, priority selection
and a step that survives navigation. It checks the returned action ID against the reloaded list.
Unknown criterion and mapping decision IDs give 404. Duplicate evidence gives 422 with
`invalid_input`. The local run used a test inbox, test-only catalog seed and temporary PostgreSQL
because Docker discovery stalled. Registration and email confirmation used the local API before
the browser run. The published catalog on a deployment depends on a separate publication decision.

### Differences found in the assessment flow

| Case                          | Spring behavior                                                 | Frontend and mock handling                                                        |
| ----------------------------- | --------------------------------------------------------------- | --------------------------------------------------------------------------------- |
| Criterion role                | Assessment accepts only target versions                         | Exploration is labeled and excluded from direct assessment                        |
| Goal changed since selection  | An accessible older revision produces 422 invalid_scope         | The user can refresh and reselect the scope                                       |
| Obsolete evidence revision    | 422 invalid_scope, pointer `#/evidenceRevisionIds`              | Offer the current revision and clear the edited revision from selection           |
| Scope limits                  | 5 evidence items, 20,000 Unicode code points, 6 target criteria | Block oversized submissions and mirror the default limits in MSW                  |
| Duplicate evidence IDs        | 422 invalid_input                                               | Reject the request before creating a run                                          |
| Unknown criterion or decision | 404 resource_not_found                                          | Clear the failed intent and ask the learner to reload                             |
| Replay                        | The same request and key return the original ID                 | Keep the same intent on an ambiguous response, verify accepted IDs before polling |
| Pending run limit             | 429 admission_limited                                           | Explain that an existing run must finish first                                    |
| Budget exhausted              | 409 budget_unavailable                                          | Keep manual planning available                                                    |

## What the assessment result means

The fake adapter exercises admission, queueing, assessment persistence and planning. It labels
its output as simulated. The live model determines the findings and their explanations.
The HTTP adapter sends one request per attempt. The existing worker handles retries and
cancellation. The answer checker validates condition coverage, allowed segment references and
citation rules. Semantic support still requires evaluation against the synthetic cases.

The loopback HTTP test feeds a synthetic Gemini response through the decoder and the
worker's citation checker. A practice segment resolves to the saved revision and offsets.
An opinion as sole support and an invented reference both fail validation. The transport
tests also cover error responses, redirects, cancellation and timeouts. From `backend` run
`./mvnw -Dtest=GeminiHttpExchangeTests,GeminiAssessmentModelTests,AnswerCheckerTests test`.

Run `python evaluation/assessment/run.py --check` at the repository root to check the scoring
logic against reference outputs. Record real model results separately with model ID, instruction
version, case IDs, unsupported findings, critical failures, latency and cost per attempt. Keep
the fake adapter selected until provider data handling, per-attempt accounting, budget and
the demo model decision have been reviewed. Use synthetic evidence for provider trials.

## Operation coverage

The snapshot below matches 57 OpenAPI method and path pairs to Orval exports, MSW registrations
and 29 Spring controller mappings. Each operation has a generated client and a mock registration.
A Spring mapping indicates a handler exists. The browser checks above cover a subset of these routes.
For example, the run endpoint handles direct assessment with empty mapping decisions. Mapping
admission and review require additional backend work. Keep their production flags off until
the live API accepts those requests. See [pending contracts](../contracts/PENDING.md).

| Method and route under /api/v1               | Client and mock operation        | Spring handler |
| -------------------------------------------- | -------------------------------- | -------------- |
| `POST /accounts`                             | `registerAccount`                | Yes            |
| `PATCH /accounts/current`                    | `updateCurrentAccount`           | Yes            |
| `PATCH /actions/{id}`                        | `updateAction`                   | Pending        |
| `POST /actions/{id}/results`                 | `recordActionResult`             | Pending        |
| `POST /actions/{id}/transitions`             | `transitionAction`               | Pending        |
| `POST /assessments/{id}/disputes`            | `recordAssessmentDispute`        | Yes            |
| `GET /assessments/{id}/gaps`                 | `listAssessmentGaps`             | Yes            |
| `GET /catalog/criteria`                      | `listPublishedCriteria`          | Yes            |
| `POST /catalog/criteria`                     | `createCriterion`                | Pending        |
| `POST /catalog/criteria/{id}/versions`       | `createCriterionVersion`         | Pending        |
| `PATCH /catalog/versions/{id}`               | `updateCriterionDraft`           | Pending        |
| `POST /catalog/versions/{id}/publish`        | `publishCriterionVersion`        | Pending        |
| `POST /catalog/versions/{id}/retire`         | `retireCriterionVersion`         | Pending        |
| `POST /catalog/versions/{id}/reviews`        | `reviewCriterionDraft`           | Pending        |
| `GET /checkpoints`                           | `listCheckpoints`                | Pending        |
| `POST /deletion-previews`                    | `previewDeletion`                | Pending        |
| `POST /deletion-requests`                    | `confirmDeletion`                | Pending        |
| `GET /deletion-requests/{id}`                | `getDeletionStatus`              | Pending        |
| `POST /email-verifications`                  | `requestEmailVerification`       | Yes            |
| `POST /email-verifications/{id}/confirm`     | `confirmEmailVerification`       | Yes            |
| `PATCH /evidence/{id}`                       | `updateEvidence`                 | Yes            |
| `GET /evidence/{id}/revisions`               | `listEvidenceRevisions`          | Yes            |
| `POST /exports`                              | `createExport`                   | Pending        |
| `GET /exports/{id}`                          | `getExport`                      | Pending        |
| `GET /exports/{id}/download`                 | `downloadExport`                 | Pending        |
| `GET /goals`                                 | `listGoals`                      | Yes            |
| `POST /goals`                                | `createGoal`                     | Yes            |
| `GET /goals/{id}`                            | `getGoal`                        | Yes            |
| `PATCH /goals/{id}`                          | `updateGoal`                     | Yes            |
| `GET /goals/{id}/actions`                    | `listGoalActions`                | Yes            |
| `POST /goals/{id}/actions`                   | `appendManualAction`             | Yes            |
| `GET /goals/{id}/assessments`                | `listGoalAssessments`            | Yes            |
| `GET /goals/{id}/evidence`                   | `listEvidence`                   | Yes            |
| `POST /goals/{id}/evidence`                  | `createEvidence`                 | Yes            |
| `GET /goals/{id}/history`                    | `listGoalHistory`                | Pending        |
| `POST /goals/{id}/inference-runs`            | `createAssessmentRun`            | Yes            |
| `POST /goals/{id}/plan-revisions`            | `savePlanStepDraft`              | Yes            |
| `POST /goals/{id}/priorities`                | `selectAssessmentPriority`       | Yes            |
| `GET /goals/{id}/reminder`                   | `getReminder`                    | Pending        |
| `PUT /goals/{id}/reminder`                   | `saveReminder`                   | Pending        |
| `GET /goals/{id}/resume`                     | `getGoalResume`                  | Pending        |
| `POST /goals/{id}/reviews`                   | `createGoalReview`               | Pending        |
| `POST /goals/{id}/transitions`               | `transitionGoal`                 | Yes            |
| `GET /inference-runs/{id}`                   | `getAssessmentRun`               | Yes            |
| `POST /inference-runs/{id}/cancel`           | `cancelInferenceRun`             | Yes            |
| `GET /inference-runs/{id}/mapping-proposals` | `listMappingProposals`           | Pending        |
| `POST /mapping-proposals/{id}/decisions`     | `recordMappingDecision`          | Pending        |
| `POST /personal-criteria`                    | `createPersonalCriterion`        | Pending        |
| `GET /personal-criteria/{id}/versions`       | `listPersonalCriterionVersions`  | Pending        |
| `POST /personal-criteria/{id}/versions`      | `createPersonalCriterionVersion` | Pending        |
| `POST /recoveries`                           | `requestRecovery`                | Yes            |
| `POST /recoveries/{id}/confirm`              | `confirmRecovery`                | Yes            |
| `GET /reminders/{id}/deliveries`             | `listReminderDeliveries`         | Pending        |
| `POST /sessions`                             | `createSession`                  | Yes            |
| `GET /sessions/current`                      | `getCurrentSession`              | Yes            |
| `DELETE /sessions/current`                   | `endCurrentSession`              | Yes            |
| `POST /suggestions/{id}/feedback`            | `recordSuggestionFeedback`       | Pending        |
