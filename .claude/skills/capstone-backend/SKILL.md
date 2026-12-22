---
name: "capstone-backend"
description: "Conventions for all Java and Spring Boot code in this repository: stack and versions, package layout, layers, error mapping, security, configuration, logging. Use when scaffolding backend/, writing or reviewing Java, adding a dependency, or changing pom.xml or application.yml."
---

# capstone-backend

Follow [the backend conventions](../../../docs/backend/conventions.md) and the [shared rules](../../../docs/governance/team-rules.md). Once `backend/` has code, copy the nearest existing module's style.

Rules that override generic Spring habits:

- Return the resource itself and `application/problem+json`. No `StandardResponse`, `PagedResponse` or `Page` on the wire.
- Look up private data by ID **and** owner. Foreign, unknown and deleted are the same `404`.
- Layers live inside business modules; other modules use only root-level types.
- Use a synchronous `@EventListener` for currentness and access changes, not `@ApplicationModuleListener`.
- No network call inside a transaction. No private text in logs.
- Do not add a broker, cache, vector store or second service without the evidence D32 asks for.

For a specific job use `capstone-contract`, `capstone-api`, `capstone-db`, `capstone-jobs` or `capstone-be-test`. For library APIs that changed in Boot 4 or later, check current documentation instead of memory. When reviewing, report each defect with the rule or AC it breaks.
