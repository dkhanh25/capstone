# UC01 goals

**Status: 0.2.0-rc.1, approved by Nam in [D39](../../docs/decisions/d39.md).** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover creating, listing, reading, revising and pausing, resuming, closing or reopening a goal. Sources: [RP10](../../report/research/rp10-data-api.md), FR02, FR03, ST01, SD02 and Figma D09, D14, D29, D35.10–12.

## Behavior

- A revision appends; a transition does not. Changing a target criterion or skill context makes dependent assessments stale. Changing the title, session time or an exploration criterion does not.
- `criteria` may be empty. The goal then has no catalog coverage and the owner works manually.
- A retired version already pinned stays pinned and reads with `selectable: false`. Selecting it anew is `409 criterion_retired`.

| Result | UI |
| --- | --- |
| `409 criterion_retired` | Keep the draft and offer a selectable version (D29.03). |
| `412 stale_revision` | Keep the draft, reload the goal and let the owner compare. |
| `422 invalid_goal` | Mark the field named in `errors`. |
| Transport failure or `503` | Keep the draft; retry a create with the same key (D29.02). |

## Assumptions to confirm

- RP10's sample sends `criterionVersionIds`. This uses `criteria: [{criterionVersionId, role}]`, because SD02 and the UI store the role of each criterion.
- RP10 `availability` is `minutesPerSession`, the only value the UI edits. FR02 also mentions deadline, priorities and obstacles; there is no field for them yet.
- "Đang chọn" in the goal list is client state. Deleting a goal is pending.
