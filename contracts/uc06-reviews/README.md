# UC06 reviews, history, drafts and resuming work

**Status: 0.3.0.** Nam chose server-side drafts on 29 December 2026 (DEC-10). The draft operations and the rules under "How the server fills it in" are new and need review by Khánh (DEC-23).

[OpenAPI 3.1](openapi.yaml) · [Independent examples](fixture.json) · [D38](../../docs/decisions/d38.md) · [Shared request and retry rules](../README.md#request-and-retry-rules)

- `createGoalReview` accepts an empty result list and nullable artifact, reflection and obstacles. Validate that supplied IDs belong to this owner and goal and match the indicated action. Recheck the plan pointer. A blocked or skipped observation leaves step state unchanged. Only an explicit transition changes the step. Keeping the plan records the existing revision. A proposed change needs separate confirmation.
- `listGoalHistory` separates action, evidence, review, feedback, plan, assessment, goal change and dispute events. `goal_change` covers a new goal revision and pausing, closing or reopening. Page newest first with a goal-bound cursor. Show the comparison reason when methods, scope or criteria differ. Never infer a proficiency delta. Redacted events carry no resource reference, summary or excerpt.
- `getGoalResume` restores permitted context, latest review and saved draft without writing. Null means no readable record. Respect hasRedactions and never repopulate inaccessible text from a client cache. Manual clarification remains available when inference is unavailable.

## Drafts

- One review draft per goal and one result draft per step, so Lan can start on a laptop and finish on a phone. `saveGoalDraft` creates or replaces it. The last write wins and nothing warns the other device.
- Saving a review removes its draft, and saving a result removes the draft of that step, in the same transaction. A replayed submit removes nothing. `discardDraft` drops one by hand.
- Autosave after a short pause in typing, not on every key. Discard instead of saving an empty text.

## How the server fills it in

- `resume.action` is the first open step in plan order, trying `in_progress`, `planned`, `paused`, then `blocked`, like the Today page.
- `resume.nextStep` follows the latest review only while that review is the newest event of the goal. After any later work it comes from the current state and `basisReviewId` is null. No model is involved.
- `history.reviewId` on a `plan_revision` is the latest review, when that review chose `revise_plan`. It links every plan change until the next review. The client sends nothing.
- `history.resourceId` is the goal for `goal_change`, the evidence, the step for `action_transition`, the suggestion for `feedback`, and the record itself for the other kinds.
- `history.comparison` compares an assessment with the one just before it in this goal: a new version of a shared criterion, then another method or model, then another set of criteria or skill context. New evidence alone stays `comparable`.
- `summary` is Vietnamese and ready to show. A step appears under its current name.
- Pausing, closing and reopening a goal are recorded from this version on. Earlier ones are not in the history.
- `redacted` events and `hasRedactions: true` need deletion (BE-38). Until then they never occur.

`nextChoice` records an intention and changes nothing else. `keep_plan` keeps working on the current plan, `revise_plan` edits it, `clarify` answers an open question, `pause` stops for now and `reassess` asks for a new assessment. The UI calls the matching operation separately. [D39](../../docs/decisions/d39.md) removed `continue`. Review against [FR09](../../docs/requirements/functional/fr09.md) and [FR16](../../docs/requirements/functional/fr16.md), especially review retention and redaction.
