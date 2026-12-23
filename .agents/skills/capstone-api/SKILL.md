---
name: "capstone-api"
description: "Implement or change a backend REST endpoint end to end from its contract: controller, service, DTOs, idempotency, If-Match, ownership checks and tests. Use for requests such as code this API, implement UC05, or add an endpoint. If no contract exists, use capstone-contract first."
---

# capstone-api

Follow [Implement an API slice](../../../docs/backend/api-slice.md) with the [backend conventions](../../../docs/backend/conventions.md).

1. Find the operation in [the endpoint inventory](../../../docs/backend/domain-map.md#modules-and-endpoint-inventory) and open its contract and fixture. Without a contract, write that first.
2. List success, error, foreign-owner, stale, concurrent and replay cases before coding.
3. Use `capstone-db` for schema work, `capstone-jobs` for `202` operations and `capstone-be-test` for tests.
4. Keep the documented order of checks. It decides which status a client sees.
5. Work through the definition of done and report the real build output, including anything skipped.

## On Antigravity

Follow [Antigravity orchestration](../../../docs/governance/antigravity-orchestration.md). The plan names the contract, the controller/service/DTO files, the ordered case list from step 2 and the verify command.
