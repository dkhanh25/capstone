# UC11 personal criteria

**Status: 0.2.0-rc.1, approved by Nam in [D39](../../docs/decisions/d39.md).** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover creating a private criterion, adding a version and reading versions. Sources: [RP10](../../report/research/rp10-data-api.md), FR12, SD02 and Figma D15, D30.01–04.

## Behavior

- Use `versionId` as `criterionVersionId` when selecting it in a [goal](../uc01-goals/README.md). A new version does not move goals that pinned an earlier one.
- Empty `sources` means "Do bạn định nghĩa". No level or catalog equivalence is given.

| Result | UI |
| --- | --- |
| `409 criterion_changed` | Reload the versions and keep the edited text. |
| `422 invalid_criterion` | Mark the missing title or condition. |
| Transport failure or `503` | Keep the draft and retry with the same key (D30.02). |

## Differences and assumptions to confirm

- D15.02 rejects an unclear condition. The server only checks that it is not blank, because it cannot judge observability without the model. RP11 reports that case later as a coverage limitation.
- The UI shows codes such as `API-02`. No record defines a code for private criteria, so none is returned.
- **No operation lists the owner's private criteria**, which the picker in D14.05 needs. Archiving and deletion (D30.05–07) are also pending.
