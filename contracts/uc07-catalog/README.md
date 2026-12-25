# UC07 shared catalog

**Status: 0.2.0-rc.1, approved by Nam in [D39](../../docs/decisions/d39.md).** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover the published list used in UC01 and the operator steps: create, add a version, edit, review, publish and retire. Sources: [RP10](../../report/research/rp10-data-api.md), FR03, FR15, ST06, SD08, the [criterion contract](../../docs/domain/skill-catalog-and-rubric.md) and Figma D08.06–08, D20, D26.

## Behavior

- A draft may be incomplete. Publishing requires every field and an approved review of exactly the current content. Editing clears that review.
- Published content never changes. A correction is a new version, and goals keep the version they pinned.
- The reviewer is the signed-in account and the server sets the date.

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
- **No operation reads a draft**, so an operator who reloads the page cannot reopen one. See PENDING before building D20.01.
- Fixture text is synthetic and records no real content review.
