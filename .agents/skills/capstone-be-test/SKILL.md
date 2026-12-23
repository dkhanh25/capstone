---
name: "capstone-be-test"
description: "Write, run or debug backend tests: contract validation, Testcontainers PostgreSQL, MockMvc, concurrency, clock-driven job cases and layer boundaries. Use when adding Java tests, when a backend test fails or is slow, or before reporting backend work done."
---

# capstone-be-test

Follow [Backend testing](../../../docs/backend/testing.md).

- Test behavior from the contract and AC, including what must not change.
- Validate responses against `contracts/**/openapi.yaml`, plus status and headers.
- Use real PostgreSQL and the mutable clock. No H2, no `sleep`.
- When a test fails, find the cause. Do not weaken the assertion, skip the test or edit the contract to make it pass.
- Compile once, then run independent groups in parallel. Report counts and failures from the actual output.

## On Antigravity

Follow [Antigravity orchestration](../../../docs/governance/antigravity-orchestration.md). Compile once with `.\mvnw.cmd -q test-compile`, then run independent `surefire:test -Dtest=…` groups as background commands.
