# Assessment run contract

[OpenAPI 3.1](openapi.yaml) specifies the shared assessment and mapping operations under `/api/v1`. [Shared JSON fixture](fixture.json) provides HTTP examples and deterministic worker scenarios. The scope follows [RP10](../../report/research/rp10-data-api.md#3-api-theo-use-case), [RP11](../../report/research/rp11-inference.md) and [SD04b/SD04c](../../report/images/component-sequences/index.md).

## HTTP boundary

| Operation | Input | Success |
| --- | --- | --- |
| `POST /goals/{id}/inference-runs` | `Idempotency-Key`, `taskKind: assessment`, and explicit goal, evidence, criterion and mapping-decision revision IDs | `202`, `Location`, public run ID, accepted scope and deadline |
| `GET /inference-runs/{id}` | Public run ID and current session | `200`, run state, nullable reason, deadline and authorized assessment reference |

- Treat every list of revision IDs as a set. Reject duplicates, pin the exact authorized selection, and reject incompatible scope before admission. `mappingDecisionIds` is explicit even when empty so review decisions cannot change underneath the request. The worker checks applicability and honors rejected mappings for the pinned scope.
- One run takes at most 5 evidence revisions, 20,000 Unicode characters of evidence text in total and 6 criteria. A larger scope is `422 invalid_scope` with a pointer to the list.
- The API returns one aggregate assessment reference even when multiple criteria are requested. Its `currentness` is independent of `state`. Obtain rubric findings through the separate RP10 assessment read surface. An insufficient-evidence assessment is a valid `succeeded` run with an assessment reference.
- After admission, claim, restart and automatic retry keep the same run ID. Polling stays `pending` until terminal. A delayed output cannot commit after expiry, cancellation, deletion or loss of claim. If a newer revision exists and the pinned input still has permission, a valid result can be stored as historical. Do not expose a blocked run or its references.
- Treat a transport error as ambiguous. Retry the original submission using its key. If admitted, the replay keeps run ID and deadline. Fetch live status via `Location`, since a replay returns the original admission snapshot. A new attempt chosen by the owner after terminal failure uses a fresh key.
- Handle HTTP errors via `application/problem+json` and `code`. Handle admitted-run failures through the successful GET response's `state` and `reason`. A poll failure does not prove that the job failed. When the tab returns, poll again using the same run ID.
- Use the [UC00 bearer credential](../uc00-accounts/README.md). [Cancellation](../uc03-cancel/README.md) shares the polling response schema.

## Mapping branch for DEC-2

Keep createAssessmentRun and getAssessmentRun as stable operation IDs. For `taskKind: mapping`, omit mappingDecisionIds. The accepted scope omits it too. Mapping polling and cancellation carry `taskKind: mapping` and empty resultRefs. Once successful, fetch the [proposal list](../uc03-mapping/README.md) by run ID. Assessment success still returns exactly one assessment reference. See the [cross-contract fixture](../uc03-mapping/fixture.json).

## Plan branch for BE-23

Added on 2026-12-28, following [RP20](../../report/research/rp20-next-step-instruction.md). `taskKind: plan` asks for one suggested step. Its `focus` is the current priority, for a new step, or a step that is not finished, for a changed version of it. `availableMinutes` is the longest step the owner can take now; null uses the session length of the goal, or 30. The accepted scope returns the resulting `minutes`. Polling and cancellation carry `taskKind: plan` and empty resultRefs. After success read the [suggestions of the goal](../uc05-progress/README.md) and take the item with this run ID. The run never writes to the plan.

## Using the same fixture

Start each scenario from `setup` with a fresh store and use the fixed clock. In a fixture scenario, resolve `baseProviderOutcome` and `lateOutputScenario` through the named scenario's provider output. Apply any scenario overrides to a copy of the shared setup.

| Consumer | Fixture section |
| --- | --- |
| Frontend | Use `setup.post`, `setup.get`, `setup.http` and `scenarios.*.http` for request/response mocks. In the insufficient scenario, the assessment read returns the support value from `expectedCommit`. |
| Backend | Seed the revisions and owner access from `setup`. Compare HTTP status, response schema, scope, `Location` and problem codes. Check generated correlation IDs for format, uniqueness and propagation. Fixture UUIDs are deterministic examples. |
| Worker | Seed `setup.worker.job` and its claim. Feed the local-reference projection to the fake adapter and return the chosen `providerOutcome`. Use the clock and claim generation to assert `expectedCommit`. Provider output is checked before commit. The worker derives aggregate support and currentness. |

The timeout scenario reads the run at the deadline, then supplies late output. The restart scenario checks that a stale generation cannot commit even when the current generation has not finalized yet. The deleted and different-owner scenarios both return the same `404` body. For these fixtures, synthetic source segments and provider outputs live only in the worker setup. The public POST and GET examples contain IDs and state.

Formatting rules follow [OpenAPI 3.1](https://spec.openapis.org/oas/v3.1.0.html), [HTTP Semantics](https://www.rfc-editor.org/rfc/rfc9110.html#name-202-accepted) and [Problem Details](https://www.rfc-editor.org/rfc/rfc9457.html). Fixture expectations are contract examples. They do not record application, provider or performance test results.
