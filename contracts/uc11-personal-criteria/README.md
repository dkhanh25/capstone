# UC11 personal criteria

**Status: 0.3.0. [D39](../../docs/decisions/d39.md) approved the first version; the list, archiving and the length limits are new and need review (DEC-22).** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover creating a private criterion, adding a version, reading versions, listing the owner's criteria and archiving. Sources: [RP10](../../report/research/rp10-data-api.md), FR12, SD02 and Figma D14.05, D15, D30.01–06.

## Behavior

- Use `versionId` as `criterionVersionId` when selecting it in a [goal](../uc01-goals/README.md). A new version does not move goals that pinned an earlier one.
- The picker reads `GET /personal-criteria?state=active`, so nobody has to type an ID. Each item carries its latest version.
- Archiving stops new selection and new versions. A goal that already pinned a version keeps it and its results, and reads it with `selectable: false`. It cannot be undone, like retiring a shared version.
- A title has at most 200 characters. There are at most 10 conditions of 1,000 characters and 10 sources of 500, because every condition is sent to the model.
- Empty `sources` means "Do bạn định nghĩa". No level or catalog equivalence is given.

| Result | UI |
| --- | --- |
| `409 criterion_changed` | Reload the versions and keep the edited text. |
| `409 invalid_transition` | The criterion is archived. Offer to create a new one from the text. |
| `422 invalid_criterion` | Mark the field named in `errors`: missing, blank or too long. |
| Transport failure or `503` | Keep the draft and retry with the same key (D30.02). |

## Differences and assumptions to confirm

- D15.02 rejects an unclear condition. The server only checks that it is not blank, because it cannot judge observability without the model. RP11 reports that case later as a coverage limitation.
- The UI shows codes such as `API-02`. No record defines a code for private criteria, so none is returned.
- Deletion (D30.07) belongs to [UC09](../uc09-deletions/README.md) and is not built yet.
