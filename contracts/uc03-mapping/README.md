# UC03 mapping review

[OpenAPI](openapi.yaml) · [HTTP cases](fixture.json) · [D37](../../docs/decisions/d37.md) · [FR05 AC01–05](../../docs/requirements/functional/fr05.md)

Approved by Khánh in D37 and by Nam in [D39](../../docs/decisions/d39.md).

## From worker to UI

1. Use the [shared inference routes](../assessment/openapi.yaml). Submit `taskKind: mapping` with a goal revision, nonempty evidence and criterion revision sets and an Idempotency-Key. Omit mappingDecisionIds on this branch. Reuse the exact key and payload after a lost response. A deliberate new run gets a new key.
2. Poll Location. The existing operation IDs stay stable for generated clients. Mapping status has `taskKind: mapping` and empty resultRefs in every state. [Cancellation](../uc03-cancel/openapi.yaml) returns the same shape even if completion wins. After success read `GET /inference-runs/{id}/mapping-proposals`. An empty successful result explains why nothing matched. Failed or canceled runs have no usable output.
3. Bind worker references to authorized inputs. Check each condition in its criterion version. Extract the exact excerpt using zero-based Unicode code points in normalized revision text with an exclusive end. Require start < end within the revision. Reject malformed or invented associations as invalid_output. Keep the method version, explanation and original proposal. Never reveal inaccessible text.
4. Follow nextCursor and show one review control per proposal. Group by criterion version and condition. The same passage can appear twice. A null latestDecision means provisional. A historical page remains readable while authorized. Disable edits and rerun mapping on new inputs.
5. Send `POST /mapping-proposals/{id}/decisions` with a fresh Idempotency-Key, latest decision ID or null, choice, nullable reason and nullable correction. Confirm selects the original. Correct supplies a complete target and offsets. Reject has no effective association. Server resolves identity, validates target scope, derives excerpts and appends an immutable decision. Return the new ID for reconsideration.

## What the backend does

Added on 2026-12-28 while implementing BE-21 and BE-22, following [RP19](../../report/research/rp19-mapping-instruction.md).

- Mapping accepts a goal criterion in any role. Assessment still needs a target.
- A page is `historical` when the skill context, the evidence or the goal's criteria changed. A change of available time keeps it `current`.
- `original` can span several sentences. A correction can use any range with text inside the revision.
- An assessment reads all selected evidence. The model is told only which links were rejected, and the backend refuses an answer that cites one. Rejections count even when `mappingDecisionIds` leaves them out.
- `mappingDecisionIds` must hold the latest decision of each proposal, about the selected evidence and criteria. Anything else is `422 invalid_scope`; an unreadable ID is `404`.
- An explicitly passed confirmation outweighs an older rejection of the same passage and condition from another run.
- Citations report `reviewed`, `provisional` or `direct`. A later rejection, correction or changed decision makes the dependent result `stale`.
- The screen should also list conditions that received no proposal, so the learner sees what is absent.

## Consistency and retries

Recheck access before replay. Replay an accepted identical intent before evaluating the current pointer. A different payload under the same key returns 409 idempotency_conflict. For a fresh key, lock the proposal, check current inputs and expectedDecisionId, then append and move the pointer in one transaction. A losing tab gets 409 decision_changed. Reload before reconsidering. A superseded basis gives 409 mapping_stale. Deleted, unknown and foreign resources give the same 404. A non-successful run gives 409 mapping_not_ready. Poll status before retrying. Handle 401 by signing in again, 400/415/422 by correcting input, and 500/503 by retrying the unchanged intent with backoff.

For assessment admission, pin explicit applicable mappingDecisionIds. Exclude rejected proposals even when the caller omits a rejection. Worker rule: snapshot eligible unreviewed proposal IDs within the selected scope at admission, label them provisional and invalidate dependent results on a relevant change. Never silently substitute later decisions. Preserve the existing assessment request shape. A review decision never upgrades support by itself.

The fixture follows g1/gr3, er8 and cv1 before assessment r1. Each case starts from its own given state. The two proposals share a passage. Rejecting mp2 preserves mp1. Correcting mp2 produces md3 without changing the original. The assessment fixture can use md1 independently.
