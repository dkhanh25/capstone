# UC03-A03 assessment dispute

[OpenAPI](openapi.yaml) and [shared fixture](fixture.json) specify the owner objection in [FR06-AC06](../../docs/requirements/functional/fr06.md) and [RP10](../../report/research/rp10-data-api.md). The fixture continues from assessment `as1` in the [assessment run fixture](../assessment/fixture.json).

## Write and return to review

1. Send `POST /api/v1/assessments/{id}/disputes` with `Idempotency-Key`, the owner's reason, and `reviewTarget: evidence | mapping`. The path pins the exact snapshot being disputed. Current and readable historical assessments are eligible.
2. Store an append-only `AssessmentDispute(id, assessmentId, ownerId, reason, reviewTarget, createdAt)` and the request receipt in one transaction. The assessment, its support and all prior decisions retain their existing values. Dispute text represents the owner's input. It supplies no independent verification and does not feed inference automatically.
3. Return `201` with the dispute receipt and a structured `review` destination. It identifies the originating goal revision and pinned inputs. The frontend uses its own routing and rechecks access via existing RP10 reads. It presents the pinned scope before offering changes using current editable versions.
4. For `evidence`, open UC02 for the original goal, focused on the listed evidence revisions. With an empty evidence list, open the goal's evidence workspace so the owner can add evidence. For `mapping`, return to UC03-M04 with the recorded proposals and decisions selected for inspection. If references have since become unavailable, show the limit and offer evidence review on the accessible goal. To make any change, the owner performs the existing evidence or mapping action. A new assessment needs an explicit new request.

Treat the reason as private owner data. Exclude it from operational logs. Apply access, export and deletion rules to the record and stored receipt. When deleted source content is repeated in the reason, redact or remove that dependent content under the existing deletion policy. Recheck access before returning any replay.

## Error and retry behavior

| Result | Client behavior |
| --- | --- |
| `404 resource_not_found` | Show that the original basis is unavailable. Avoid redirecting the objection to a newer assessment. |
| `422 mapping_review_unavailable` | Keep the reason. Let the owner choose evidence review and submit with a fresh key. |
| `422 invalid_dispute` | Keep the draft and identify the field to correct. |
| `409 idempotency_conflict` | Do not overwrite an existing objection. Use a fresh key for a confirmed new intent. |
| Transport failure or `503 service_unavailable` | Keep the draft. Retry the same submission with the same key. |

Each alternative starts from `setup` unless marked `after: base`. Override the indicated body and setup fields for that case. This contract covers recording and the immediate review handoff. Existing evidence and mapping operations perform the subsequent reads and edits.
