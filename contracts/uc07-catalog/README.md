# UC07 shared catalog

**Status: 0.3.0. [D39](../../docs/decisions/d39.md) approved the first version; the two reads for operators are new and need review (DEC-22).** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover the published list used in UC01 and the operator steps: create, add a version, edit, review, publish, retire, find drafts and read the history. Sources: [RP10](../../report/research/rp10-data-api.md), FR03, FR15, ST06, SD08, the [criterion contract](../../docs/domain/skill-catalog-and-rubric.md) and Figma D08.06–08, D20, D26.

## Behavior

- A draft may be incomplete. Publishing requires every field and an approved review of exactly the current content. Editing clears that review.
- Published content never changes. A correction is a new version, and goals keep the version they pinned.
- The reviewer is the signed-in account and the server sets the date.
- After a reload, list `GET /catalog/versions?status=draft`, then open one with `GET /catalog/versions/{id}`. Only the single read returns the `ETag` that editing, reviewing and publishing need.
- `GET /catalog/versions?criterionId=…` is the history of one criterion, with the review and the dates of each version (D26.02).
- Both reads are for operators only. Learners keep using `GET /catalog/criteria`. Private criteria never appear here.

| Result | UI |
| --- | --- |
| `403 forbidden` | Leave the operator area. The role gives no access to private records. |
| `409 catalog_review_required` | Open the review form (D20.02). |
| `409 catalog_identity_exists` | Keep the draft and change the code or version label. |
| `412 stale_revision` | Reload before reviewing or publishing. |
| `422 invalid_criterion` | List the missing fields from `errors`. |

## Assumptions to confirm

- The operator chooses `code` and `versionLabel`. RP10 only has `versionNo`.
- The UI shows a reviewer name as a form value; here it comes from the session. Whether authors may review their own draft is not decided, so nothing blocks it.
- Fixture text is synthetic and records no real content review.
