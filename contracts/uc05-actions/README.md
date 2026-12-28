# UC05 plan steps

**Status: 0.4.0. Reading, editing and changing state are approved by Nam in [D39](../../docs/decisions/d39.md). Reorder and split were added on 2026-12-28 and still need review by Nam and Khánh.** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover reading the current plan, editing a step and changing its state. New steps are saved with `POST /goals/{id}/plan-revisions` in the [UC04 contract](../uc04/README.md). Sources: [RP10](../../report/research/rp10-data-api.md), FR08, ST02, SD06 and Figma D03, D04, D34.

## Behavior

- `planRevisionId` in the list is the value to send as `expectedPlanRevisionId` when saving a step. Editing a step creates a new plan revision; changing its state does not.
- Completing needs a result and stores both together. It never changes evidence or an assessment.
- Reordering sends every step of the current plan once. Results, states and etags stay, only `position` changes. Finished steps may move too.
- Splitting follows D34.02–04: step 03 keeps its ID, state and results and takes the first part. The second part is a new planned step right after it, with the same source priority. Only a step that is not completed or skipped can be split.
- Neither takes an `Idempotency-Key`: a repeat fails on the expected plan or the tag, so nothing is written twice.
- `etag` is in the body because no single-action GET exists.
- Editing with a [suggested change](../uc05-progress/README.md#suggested-steps) sends its `suggestionVersionId`. It does not count as a change by itself.

| Result | UI |
| --- | --- |
| `409 invalid_transition` | Reload the step and show its actual state. |
| `409 plan_changed` | Reload the plan, show its current order and let the owner arrange it again. |
| `412 stale_revision` | Keep the text and reload. After a lost response, check whether the result was already saved. |
| `422 result_required` | Ask for a note or an evidence revision. |
| `422 invalid_plan_step` or `invalid_input` | Mark the field and keep the text. |

## Differences and assumptions to confirm

- **Reopen returns to `planned`** as in ST02. Figma D34.08–09 says "Đang làm".
- `complete` is also allowed from `planned`. The ST02 table omits it, but its review note and RP10 allow work done elsewhere.
- `skip` is allowed only from `planned`, as in ST02. Figma D19.04 skips a step that is in progress.
- Complete with either a new `result` or a [saved resultId](../uc05-progress/README.md) on the same owner, action and revision. Linking preserves the original result. It must come from the current content of the step, otherwise `422 result_required`. Drafts are pending.
