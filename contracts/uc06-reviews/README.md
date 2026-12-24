# UC06 reviews, history and resuming work

[OpenAPI 3.1](openapi.yaml) · [Independent examples](fixture.json) · [D38](../../docs/decisions/d38.md) · [Shared request and retry rules](../README.md#request-and-retry-rules)

- `createGoalReview` accepts an empty result list and nullable artifact, reflection and obstacles. Validate that supplied IDs belong to this owner and goal and match the indicated action. Recheck the plan pointer. A blocked or skipped observation leaves step state unchanged. Only an explicit transition changes the step. Keeping the plan records the existing revision. A proposed change needs separate confirmation.
- `listGoalHistory` separates action, evidence, review, feedback, plan and assessment events. Page newest first with a goal-bound cursor. Show the comparison reason when methods, scope or criteria differ. Never infer a proficiency delta. Redacted events carry no resource reference, summary or excerpt.
- `getGoalResume` restores permitted context, latest review and saved draft without writing. Null means no readable record. Respect hasRedactions and never repopulate inaccessible text from a client cache. Draft writes remain in BE-25. Manual clarification remains available when inference is unavailable.

Proposed event and nextChoice values are in the schema. Review against [FR09](../../docs/requirements/functional/fr09.md) and [FR16](../../docs/requirements/functional/fr16.md), especially review retention and redaction.
