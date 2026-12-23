---
name: "capstone-db"
description: "PostgreSQL schema, Flyway migrations, JPA entities, repositories, revisions, owner-scoped keys, currentness, deletion and query tuning for the backend. Use when adding or changing a table, entity, repository, index or query."
---

# capstone-db

Follow [Persistence and migrations](../../../docs/backend/persistence.md). Take meaning from [RP10 sections 1 and 2](../../../report/research/rp10-data-api.md), not from the column list alone.

- Flyway owns the schema. Never edit a migration that has been shared; add the next version.
- Every private table has `owner_id`; links between private rows use composite keys that include it.
- Content changes append a revision. Do not update revision, decision or dispute rows.
- For each new table, state how deletion reaches it.
- Test against real PostgreSQL. Ask before running destructive SQL on any database you did not start for the test.

## On Antigravity

Follow [Antigravity orchestration](../../../docs/governance/antigravity-orchestration.md). Hand back before destructive SQL or before editing an existing migration.
