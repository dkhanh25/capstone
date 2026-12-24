# UC05 manual steps, results and feedback

[OpenAPI 3.1](openapi.yaml) · [Independent examples](fixture.json) · [D38](../../docs/decisions/d38.md) · [Shared request and retry rules](../README.md#request-and-retry-rules)

- Use `appendManualAction` for D03.05. Require the completion condition. Append exactly one step with no priority using the same transaction as [UC04](../uc04/README.md). Use only one route per intent. Check expectedPlanRevisionId, including null for the first revision. Return 409 plan_changed on concurrent edits.
- Use `recordActionResult` for a committed note or accessible evidence revision. Check If-Match against the action tag, save the pinned action revision and return the new ETag. Planned, in-progress and blocked actions keep their state. This is separate from draft saving. [Completion](../uc05-actions/README.md) may reference this resultId on the same revision. No automatic evidence admission, new assessment or duplicated result.
- Proposed FR10 behavior for BE-24 uses `recordSuggestionFeedback` with the exact suggestion version and expectedFeedbackId, initially null. Append a revision to edit. Withdraw with a null reason and remove private text. Stale pointers or changed suggestions require reload. BE-23 still needs to supply suggestion IDs. Feedback leaves plans, skill and catalog unchanged.

Covers [FR08](../../docs/requirements/functional/fr08.md), [FR09](../../docs/requirements/functional/fr09.md), [FR10](../../docs/requirements/functional/fr10.md) and ST02.
