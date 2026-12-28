# docs/backend

Shared backend guidance for anyone writing Spring Boot code here. Claude reaches these files through `.claude/skills/` and Antigravity through `.agents/skills/`; other apps can open them directly.

- [Backend tickets](../project/tickets.md) — Work split by milestone with dependencies and open decisions (Vietnamese).
- [Domain map for backend work](domain-map.md) — What the product does, module ownership, state machines, endpoint inventory and unresolved specification gaps.
- [Backend conventions](conventions.md) — Stack, package layout, layering, error mapping, configuration, security and logging.
- [Write an API contract](contract-first.md) — OpenAPI 3.1 and fixture before code, for operations that have none.
- [Implement an API slice](api-slice.md) — Endpoint workflow, idempotency, If-Match and definition of done.
- [Persistence and migrations](persistence.md) — Flyway, entities, revisions, owner-scoped keys and currentness.
- [Provider trial for Nam](provider-trial.md) — Offline checks, synthetic model comparison, worker smoke test and rollback.
- [Durable jobs and inference admission](jobs.md) — Admission, claim, lease, finalization, cancellation and deadlines.
- [Backend testing](testing.md) — Test layers, contract validation, race cases and commands.
