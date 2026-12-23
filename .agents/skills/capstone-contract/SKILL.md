---
name: "capstone-contract"
description: "Write or change an OpenAPI 3.1 contract and shared JSON fixture under contracts/. Use before implementing any endpoint that has no openapi.yaml, or when a request, response or error code changes. Not for implementing the endpoint."
---

# capstone-contract

Follow [Write an API contract](../../../docs/backend/contract-first.md). Load the RP10 row, use-case steps, acceptance conditions and state table for this slice only.

- Contract before code; do not generate it from controllers.
- Cover the alternative and error branches, not only success.
- Ask about a choice that changes behavior and that no record decides; give a recommendation. Do not hide it in the schema.
- Validate every fixture body against its schema and report the result.
- The frontend depends on this file: list what changed for the frontend owner.

## On Antigravity

Follow [Antigravity orchestration](../../../docs/governance/antigravity-orchestration.md). The plan names the contract path, fixture path and the FR/UC/AC IDs covered; hand back on any behavior choice no record decides.
