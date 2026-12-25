# UC09 data export

**Status: 0.2.0-rc.2, approved by Nam in [D39](../../docs/decisions/d39.md).** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover requesting an export, reading its progress and downloading it. Sources: [RP10](../../report/research/rp10-data-api.md), FR01-AC03, NFR07-AC01, SD10 and Figma D11.06, D22.01–10, D25.10.

## Behavior

- A request returns `202` and `Location`. Poll the status; failure is a `200` with `state: failed`.
- The file is available for at most 24 hours. Owner, expiry and deletions are checked again at download.

| Result | UI |
| --- | --- |
| `409 export_not_ready` | Return to the progress view. |
| `410 export_expired` | Offer a new export (D22.05). |
| `410 export_withdrawn` | Explain that content was removed and ask for the scope again (D25.10). |
| `422 invalid_input` | Correct the scope or goal. |

## Assumptions to confirm

- `scope: goal` comes from the UI; RP10 only shows `account`.
- `expired`, the failure reasons and `export_withdrawn` are proposed names. SD10 names only pending, ready and failed.
- **The content sections of the file are not specified.** NFR07-AC01 needs a documented schema before the export slice is done.
