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

The recorded `modelOrigin` identifies the adapter or models that contributed to each assessment.
The learner can inspect simulated and live results in the same history after a configuration change.
See [Nam's provider trial](../docs/backend/provider-trial.md) for offline checks, synthetic trials,
failure handling and rollout.

## Operation coverage

As of `98c43bf`, all 61 OpenAPI method and path pairs have an Orval export, 44 match a Spring
controller mapping and 57 have a frontend mock registration. The four new operations require
mock scenarios and UI integration. Keep optional flows behind feature flags until verified.
These counts describe static coverage. The local browser flow above exercises the direct assessment
path with a synthetic account. See [pending contracts](../contracts/PENDING.md).

| Method and path under /api/v1                | Operation                        | Spring handler | Mock    |
| -------------------------------------------- | -------------------------------- | -------------- | ------- |
| `POST /accounts`                             | `registerAccount`                | Yes            | Yes     |
| `PATCH /accounts/current`                    | `updateCurrentAccount`           | Yes            | Yes     |
| `PATCH /actions/{id}`                        | `updateAction`                   | Yes            | Yes     |
| `POST /actions/{id}/results`                 | `recordActionResult`             | Yes            | Yes     |
| `POST /actions/{id}/split`                   | `splitAction`                    | Yes            | Pending |
| `POST /actions/{id}/transitions`             | `transitionAction`               | Yes            | Yes     |
| `POST /assessments/{id}/disputes`            | `recordAssessmentDispute`        | Yes            | Yes     |
| `GET /assessments/{id}/gaps`                 | `listAssessmentGaps`             | Yes            | Yes     |
| `GET /catalog/criteria`                      | `listPublishedCriteria`          | Yes            | Yes     |
| `POST /catalog/criteria`                     | `createCriterion`                | Yes            | Yes     |
| `POST /catalog/criteria/{id}/versions`       | `createCriterionVersion`         | Yes            | Yes     |
| `PATCH /catalog/versions/{id}`               | `updateCriterionDraft`           | Yes            | Yes     |
| `POST /catalog/versions/{id}/publish`        | `publishCriterionVersion`        | Yes            | Yes     |
| `POST /catalog/versions/{id}/retire`         | `retireCriterionVersion`         | Yes            | Yes     |
| `POST /catalog/versions/{id}/reviews`        | `reviewCriterionDraft`           | Yes            | Yes     |
| `GET /checkpoints`                           | `listCheckpoints`                | Pending        | Yes     |
| `POST /deletion-previews`                    | `previewDeletion`                | Pending        | Yes     |
| `POST /deletion-requests`                    | `confirmDeletion`                | Pending        | Yes     |
| `GET /deletion-requests/{id}`                | `getDeletionStatus`              | Pending        | Yes     |
| `POST /email-verifications`                  | `requestEmailVerification`       | Yes            | Yes     |
| `POST /email-verifications/{id}/confirm`     | `confirmEmailVerification`       | Yes            | Yes     |
| `PATCH /evidence/{id}`                       | `updateEvidence`                 | Yes            | Yes     |
| `GET /evidence/{id}/revisions`               | `listEvidenceRevisions`          | Yes            | Yes     |
| `POST /exports`                              | `createExport`                   | Pending        | Yes     |
| `GET /exports/{id}`                          | `getExport`                      | Pending        | Yes     |
| `GET /exports/{id}/download`                 | `downloadExport`                 | Pending        | Yes     |
| `GET /goals`                                 | `listGoals`                      | Yes            | Yes     |
| `POST /goals`                                | `createGoal`                     | Yes            | Yes     |
| `GET /goals/{id}`                            | `getGoal`                        | Yes            | Yes     |
| `PATCH /goals/{id}`                          | `updateGoal`                     | Yes            | Yes     |
| `GET /goals/{id}/actions`                    | `listGoalActions`                | Yes            | Yes     |
| `POST /goals/{id}/actions`                   | `appendManualAction`             | Yes            | Yes     |
| `PUT /goals/{id}/actions/order`              | `reorderActions`                 | Yes            | Pending |
| `GET /goals/{id}/assessments`                | `listGoalAssessments`            | Yes            | Yes     |
| `GET /goals/{id}/evidence`                   | `listEvidence`                   | Yes            | Yes     |
| `POST /goals/{id}/evidence`                  | `createEvidence`                 | Yes            | Yes     |
| `GET /goals/{id}/history`                    | `listGoalHistory`                | Pending        | Yes     |
| `POST /goals/{id}/inference-runs`            | `createAssessmentRun`            | Yes            | Yes     |
| `POST /goals/{id}/plan-revisions`            | `savePlanStepDraft`              | Yes            | Yes     |
| `POST /goals/{id}/priorities`                | `selectAssessmentPriority`       | Yes            | Yes     |
| `GET /goals/{id}/priorities`                 | `getPriorityOrder`               | Yes            | Pending |
| `PUT /goals/{id}/priorities`                 | `savePriorityOrder`              | Yes            | Pending |
| `GET /goals/{id}/reminder`                   | `getReminder`                    | Pending        | Yes     |
| `PUT /goals/{id}/reminder`                   | `saveReminder`                   | Pending        | Yes     |
| `GET /goals/{id}/resume`                     | `getGoalResume`                  | Pending        | Yes     |
| `POST /goals/{id}/reviews`                   | `createGoalReview`               | Pending        | Yes     |
| `POST /goals/{id}/transitions`               | `transitionGoal`                 | Yes            | Yes     |
| `GET /inference-runs/{id}`                   | `getAssessmentRun`               | Yes            | Yes     |
| `POST /inference-runs/{id}/cancel`           | `cancelInferenceRun`             | Yes            | Yes     |
| `GET /inference-runs/{id}/mapping-proposals` | `listMappingProposals`           | Yes            | Yes     |
| `POST /mapping-proposals/{id}/decisions`     | `recordMappingDecision`          | Yes            | Yes     |
| `POST /personal-criteria`                    | `createPersonalCriterion`        | Pending        | Yes     |
| `GET /personal-criteria/{id}/versions`       | `listPersonalCriterionVersions`  | Pending        | Yes     |
| `POST /personal-criteria/{id}/versions`      | `createPersonalCriterionVersion` | Pending        | Yes     |
| `POST /recoveries`                           | `requestRecovery`                | Yes            | Yes     |
| `POST /recoveries/{id}/confirm`              | `confirmRecovery`                | Yes            | Yes     |
| `GET /reminders/{id}/deliveries`             | `listReminderDeliveries`         | Pending        | Yes     |
| `POST /sessions`                             | `createSession`                  | Yes            | Yes     |
| `GET /sessions/current`                      | `getCurrentSession`              | Yes            | Yes     |
| `DELETE /sessions/current`                   | `endCurrentSession`              | Yes            | Yes     |
| `POST /suggestions/{id}/feedback`            | `recordSuggestionFeedback`       | Pending        | Yes     |
