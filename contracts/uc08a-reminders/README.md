# UC08a review reminders

**Status: 0.2.0-rc.2, approved by Nam in [D39](../../docs/decisions/d39.md).** Shared conventions and assumptions: [contracts index](../README.md). Open points: [PENDING](../PENDING.md).

[OpenAPI](openapi.yaml) and [fixture](fixture.json) cover reading and saving a goal's reminder and reading email handover states. Sources: [RP10](../../report/research/rp10-data-api.md), FR13, ST07, ST08, SD09 and Figma D10.02–04, D21, D28.

## Behavior

- One reminder per goal. Before the first save it reads as `disabled` with `scheduleVersion: 0`, so the first save uses the same `If-Match` rule.
- Reschedule and snooze are saves with a new time. "Gỡ lịch" is `state: disabled`. Undelivered older versions become `suppressed`.
- Email is off until the owner turns it on. `submitted` means the provider accepted it, not that it arrived. `unknown` is not resent.

| Result | UI |
| --- | --- |
| `412 stale_revision` | Reload the schedule before saving again. |
| `422 invalid_schedule` | Keep the values and mark the time or time zone. |

## Assumptions to confirm

- The default reminder on first read is a proposal; RP10 does not say what an unset reminder returns.
- The UI labels a reminder "Rà soát bước 03" and returns to that step. RP10 links it only to the goal, so the UI finds the step after opening the goal.
- The email provider is not chosen. That affects delivery, not these shapes.
