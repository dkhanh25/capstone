# UC03 assessment history

[OpenAPI 3.1](openapi.yaml) · [Independent examples](fixture.json) · [BE-07 and DEC-3](../../docs/project/tickets.md)

Draft 0.2.0-rc.1 for Nam and Khánh to review. Khánh selected one ID per successful run for this draft. BE-07 still depends on joint agreement and BE-06.

## Reading a result

Call `GET /api/v1/goals/{id}/assessments` as the goal owner. Follow `nextCursor` until null. Match the [run result](../assessment/README.md) by `assessmentId`, even if another run completed first. Render one card per criterion version in D08.01–03. Show condition reasons and exact excerpts on D32.15. Offsets count Unicode code points in normalized text. The fixture joins the two RP11 segments with one newline.

- In `partial`, R1 and R2 have evidence. R3 is missing. Its `gap-r3-a1` matches the [UC04 fixture](../uc04/fixture.json). Use server-issued IDs and keep R1–R3 local to their criterion version.
- In `mixed`, cv1 is stale while cv2 remains current. Display each badge separately. Only a current criterion can supply a new priority. Reads never change a priority or start a run.
- Compare pinned inputs, method and model across runs for D35.04–05. Show the changed sources beside the findings. A method-only change is a reinterpretation. No proficiency level is inferred. A [dispute](../uc03-dispute/README.md) still references the original assessment.

## Review before implementation

1. [RP10 §1](../../report/research/rp10-data-api.md) stores the criterion on Assessment. Proposed split into an assessment header and one result per selected criterion version, unique within the assessment. Enforce at most one current result per goal and logical criterion. Apply [ST05](../../report/images/rp08/st05-state.svg) per result. Preserve the run receipt as issued at completion.
2. [UC04](../uc04/openapi.yaml) has a single currentness field. Agree how to expose mixed freshness before enabling selection. Recommend returning currentness per gap and rechecking its criterion on writes. Until then disable selection for mixed snapshots. DEC-8 remains separate. [RP11](../../report/research/rp11-inference.md) only emits supported, missing or conflicting findings.
3. Draft assumptions include omitting the entire snapshot when a dependency is redacted, filtering before pagination, and binding cursors to owner and goal. Use the shared limit of 1–100, default 20. The 401 example follows [D36](../../docs/decisions/d36.md).

## Failure and retry

An empty page means no readable results on this page. Failed and canceled runs contribute no items. A stale or historical result stays readable while authorized. Reset invalid pagination on 400. On 401 sign in again. On 404 clear the view and show the same unavailable message for unknown, deleted and foreign goals. Retry a failed GET on 500 or 503 with bounded backoff, preserving the cursor and rechecking access. No body, idempotency key or revision precondition applies.

## Coverage

[UC03 M05–M06, A01–A03 and E01–E03](../../report/research/rp07-use-cases.md) and [SD05](../../report/diagrams/rp08/component-sequences.txt) define the read context. [FR06 AC01–05](../../docs/requirements/functional/fr06.md) and [FR09 AC02](../../docs/requirements/functional/fr09.md) guide the fields. The backend must verify scope membership, distinct criterion and condition keys, exact spans, both sides of a conflict and support aggregation. Schema checks alone cannot establish these rules.
