# UC05 plan steps

**Status: 0.2.0-rc.2, approved by Nam in [D39](../../docs/decisions/d39.md).** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover reading the current plan, editing a step and changing its state. New steps are saved with `POST /goals/{id}/plan-revisions` in the [UC04 contract](../uc04/README.md). Sources: [RP10](../../report/research/rp10-data-api.md), FR08, ST02, SD06 and Figma D03, D04, D34.

## Behavior

- `planRevisionId` in the list is the value to send as `expectedPlanRevisionId` when saving a step. Editing a step creates a new plan revision; changing its state does not.
- Completing needs a result and stores both together. It never changes evidence or an assessment.
- `etag` is in the body because no single-action GET exists.

| Result | UI |
| --- | --- |
| `409 invalid_transition` | Reload the step and show its actual state. |
| `412 stale_revision` | Keep the text and reload. After a lost response, check whether the result was already saved. |
| `422 result_required` | Ask for a note or an evidence revision. |
| `422 invalid_plan_step` or `invalid_input` | Mark the field and keep the text. |

## Differences and assumptions to confirm

- **Reopen returns to `planned`** as in ST02. Figma D34.08–09 says "Đang làm".
- `complete` is also allowed from `planned`. The ST02 table omits it, but its review note and RP10 allow work done elsewhere.
- `skip` is allowed only from `planned`, as in ST02. Figma D19.04 skips a step that is in progress.
- Complete with either a new `result` or a [saved resultId](../uc05-progress/README.md) on the same owner, action and revision. Linking preserves the original result. Reordering, splitting and drafts are pending.
