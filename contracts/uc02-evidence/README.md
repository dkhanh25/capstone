# UC02 evidence and UC10 reported opinions

**Status: 0.2.0-rc.2, approved by Nam in [D39](../../docs/decisions/d39.md).** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover listing, saving and revising evidence and reading its revisions. Sources: [RP10](../../report/research/rp10-data-api.md), FR04, FR11, SD03 and Figma D05, D06, D23, D31, D36.

## Behavior

- The list carries no text. Read text from the revisions operation; its first item is the current revision. `etag` is in the body because no single-item GET exists.
- A new revision makes assessments that used the previous one stale. It never starts an analysis.
- Links are stored and never fetched. Unknown contribution, source or date stays null.

| Result | UI |
| --- | --- |
| `422 invalid_input` | Keep the text and mark the field, for example empty content (D31.03). |
| `422 invalid_provenance` | Keep everything and correct the link, source or date (D31.02). |
| `412 stale_revision` | Show the newer revision beside the unsaved text. |
| `404 resource_not_found` | Show the unavailable state without saying why. |

**Confirmed in [D35](../../docs/decisions/d35.md).** Keep existing source kinds. Remove "Đoạn mã" and "Tài liệu" as separate picker options.

## Assumptions to confirm

- The kind cannot change after creation, since RP10 stores it on the evidence item. The edit screens D06.01–03 still show a selector.
- Text is limited to 20,000 code points. The number is borrowed from the W2 run limit; no record sets a per-item limit.
- `title` comes from FR04-AC01 and the UI. `referenceUrl` is separate from `sourceRef` because the UI has both. Both are missing from RP10.
- `inUse` drives the "Đang dùng" badge and filter ([D39](../../docs/decisions/d39.md)). It is true while a current assessment result of the goal uses the item, so it stays false until BE-07 exists.
