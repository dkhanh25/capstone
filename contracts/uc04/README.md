# UC04 gap selection and plan handoff

The [OpenAPI 3.1 contract](openapi.yaml) specifies the UC04 routes and the append-one-step branch of the UC05 plan-revision route. [The shared fixture](fixture.json) starts from the partial R3 assessment in the [assessment fixture](../assessment/fixture.json). Design sources are [RP10](../../report/research/rp10-data-api.md), [UC04–UC05](../../report/research/rp07-use-cases.md) and [SD05–SD06](../../report/images/component-sequences/index.md).

## Identity and write boundaries

1. `GET /assessments/{id}/gaps` returns the opaque `gapId` issued by the server for one condition in one assessment. Repeated reads of that assessment keep the ID. A later assessment gets a new ID even when its condition is also R3. The server keeps a unique binding to assessment, criterion version and condition, and derives evidence scope from that assessment. R3 is the display reference within a criterion version.
2. `POST /goals/{id}/priorities` accepts `gapId`, `expectedPriorityId` and the owner's edited `reason`. Save a new immutable priority selection and atomically move the active focus. The expectation prevents a second tab from silently replacing a more recent selection. Other backlog or ordering actions remain part of the broader UC04 workflow. This write leaves the plan unchanged.
3. Open the handoff draft in the UI with the returned `priority.id`, `priority.basis`, `priority.reason` and `basePlanRevisionId`. The step can come from a manual edit or a suggestion. Discarding it sends no write and retains the already saved priority. This contract covers the handoff and save. Cross-session draft recovery remains part of UC06.
4. `POST /goals/{id}/plan-revisions` accepts `priorityId`, `expectedPlanRevisionId` and the edited step. The server resolves the immutable priority and checks currentness in the same transaction as the plan write. Append the step and preserve the existing actions. The response returns the saved step and its resolved priority, including the original reason. For the manual path, the owner explicitly sends `priorityId: null`. The server never silently removes or replaces a stale basis.

These collection POSTs compare the expected current pointer in the body. The conflict is `409`. RP10's `If-Match` / `412` convention still applies to updates that target an existing resource version directly. Both writes use an operation-scoped `Idempotency-Key` and recheck access before replay. Use a fresh key after changing the selection, plan expectation or content. Reusing an accepted key with a different body yields `idempotency_conflict`. A replay is a receipt for the original write. The GET surfaces provide current state.

A step that started from an [AI suggestion](../uc05-progress/README.md#suggested-steps) sends its `suggestionVersionId`, whether or not the owner edited it. The field is optional and only records where the step came from.

## Order of priorities

`GET` and `PUT /goals/{id}/priorities` cover D33.01–05, added on 2026-12-28. The assistant chose this shape from those screens and [DEC-14](../../docs/decisions/d39.md); Nam and Khánh still have to review it.

- The first item is the current priority. Its `id` is the value for `expectedPriorityId`, and for `priorityId` when saving a step.
- `PUT` sends the whole order with a reason for each gap. Gaps left out are no longer ranked. Every save creates new selections, so any earlier `expectedPriorityId` gives `409 priority_changed`.
- To show D33.01, list the ranked priorities first and add the other current gaps with their `suggestedReason`.
- Entries keep their place when their assessment stops being current, with `currentness` to show it. They cannot be saved again.
- `POST` still selects one gap. It moves to the front and the others that are still current follow.
- The order never changes the plan.

## UI outcomes

[D35](../../docs/decisions/d35.md) confirms append on save. D08.19 and D33.08 should show “Đã thêm bước” with the new step.

| Outcome | UI behavior |
| --- | --- |
| `missing_evidence` | Explain what evidence or explanation is missing and allow an empty citations list. |
| `conflicting_evidence` | Present both sourced sides with their authorized citations. |
| `observed_unmet` | Comes from the condition finding `unmet` ([D39](../../docs/decisions/d39.md)). Show the expected condition and the cited observation that failed it. |
| `assessment_changed` | Keep the edit. Reopen the current assessment, or let the owner explicitly continue manually. |
| `priority_changed` | Keep the draft. Reload the selected priority and ask the owner to confirm any re-linking. |
| `plan_changed` | Keep the draft. Reload the plan, review the change and save with the new base revision after confirmation. |
| `resource_not_found` | Show an unavailable state. Do not infer whether a private resource was deleted, absent or belongs to a different owner. |
| `invalid_priority` / `invalid_plan_step` | Keep the entered values and let the owner correct them. |

Each gap carries its own `currentness`, taken from the result of its criterion. Stale and historical gaps are read-only. Successful saved actions can retain their original provenance subject to deletion and authorization rules. Citations use the RP11 half-open Unicode code point locator. The backend verifies that citations belong to the pinned evidence and that offsets and excerpts agree.
