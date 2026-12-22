# UC03 cancel an inference run

**Status: proposed 0.1.0, not yet reviewed by Khánh.** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover `POST /inference-runs/{id}/cancel`. Sources: ST03, SD04c, NFR03-AC04 and Figma D07.04, D32.09–10. Creating and reading a run stay in the [assessment contract](../assessment/README.md).

## Behavior

- Cancel and completion compete for the same pending run. The first commit wins and the response shows the real state, so the UI must read `state`.
- Repeating the request is safe. There is no body and no `Idempotency-Key`.
- `404` covers an unknown, foreign or deleted run. On a transport failure, send the request again or read the run.

## Assumption to confirm

- Canceling a finished run returns `200` with its state instead of `409`. The backend job guide says it changes nothing but gives no status code.
