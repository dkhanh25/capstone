# UC05 manual steps, results and feedback

[OpenAPI 3.1](openapi.yaml) · [Independent examples](fixture.json) · [D38](../../docs/decisions/d38.md) · [Shared request and retry rules](../README.md#request-and-retry-rules)

- Use `appendManualAction` for D03.05. Require the completion condition. Append exactly one step with no priority using the same transaction as [UC04](../uc04/README.md). Use only one route per intent. Check expectedPlanRevisionId, including null for the first revision. Return 409 plan_changed on concurrent edits.
- Use `recordActionResult` for a committed note or accessible evidence revision. Check If-Match against the action tag, save the pinned action revision and return the new ETag. Planned, in-progress and blocked actions keep their state. This is separate from draft saving. [Completion](../uc05-actions/README.md) may reference this resultId on the same revision. No automatic evidence admission, new assessment or duplicated result.
- FR10 feedback (BE-24) uses `recordSuggestionFeedback` with the exact suggestion version and expectedFeedbackId, initially null. Append a revision to edit. Withdraw with a null reason and remove private text. Stale pointers or changed suggestions require reload. Feedback leaves plans, skill and catalog unchanged.

## Suggested steps

Added on 2026-12-28 with BE-23, following the five decisions of [RP20](../../report/research/rp20-next-step-instruction.md#8-nam-đã-chốt-28122026).

1. Start a [plan run](../assessment/README.md#plan-branch-for-be-23) and poll it like the other runs.
2. Read `listGoalSuggestions`. Each gap and each step has one suggestion. Asking again adds a version, and the list shows only the latest one.
3. Show the suggestion as a draft. For a changed step (`actionId` is set), put the current step beside it.
4. Save through the existing routes: `POST /goals/{id}/plan-revisions` for a new step, `PATCH /actions/{id}` with `If-Match` for a changed one. Send `suggestionVersionId` in both. Nothing changes before the owner saves.
5. To reject a suggestion, do nothing. A rating is optional.

| Field | UI |
| --- | --- |
| `currentness: stale` | Say that the assessment or the step has changed since. Offer to ask again. |
| `sources: []` | Say that no suitable reference is available. Never add a link. |
| `estimatedMinutes` | Label it as an estimate. |
| `savedActionId` | The step is already in the plan. Link to it instead of offering to save again. |

- A suggestion never contains the answer the condition asks for. Do not add one in the UI, not even as an example.
- Feedback is used only for the next version of the same suggestion.
- Withdrawing a rating erases the reasons of its earlier revisions. A replayed key then returns the same feedback ID with a null reason.
- Withdrawing without an active rating, or with a reason, is `422 invalid_feedback`.

Covers [FR08](../../docs/requirements/functional/fr08.md), [FR09](../../docs/requirements/functional/fr09.md), [FR10](../../docs/requirements/functional/fr10.md) and ST02.
