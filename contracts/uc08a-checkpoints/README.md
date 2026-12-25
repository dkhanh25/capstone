# UC08a in-app goal checkpoints

[OpenAPI 3.1](openapi.yaml) · [Independent examples](fixture.json) · [D38](../../docs/decisions/d38.md) · [Shared request and retry rules](../README.md#request-and-retry-rules)

Pass offset-aware timestamps to `listCheckpoints`. Convert the selected local dates to instants. Include from and exclude to, so adjacent weeks do not overlap. Inverted or empty windows return 400. Keep window parameters unchanged when following nextCursor. Use the current schedule version of each enabled reminder for an active owned goal. A due item remains visible within the window until superseded, disabled, otherwise ineligible, or followed by a review of that goal recorded at or after `dueAt` ([D39](../../docs/decisions/d39.md)). Opening it is not enough. The notification view requests the last 30 days so a long absence does not hide a due item. No read creates an overdue backlog.

Proposed ordering uses dueAt then reminderId. Server time determines due vs upcoming. Recheck access and current schedule on every page. Paused, closed, deleted and foreign goals contribute no items. A checkpoint can exist with email disabled. Follow goalId to [resume](../uc06-reviews/README.md) and handle revoked access there. No email send, completion or skill change.

See [FR13](../../docs/requirements/functional/fr13.md), ST07–08 and [reminder settings](../uc08a-reminders/README.md). This slice uses goal-level schedules.
