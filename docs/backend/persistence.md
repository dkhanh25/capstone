---
type: "Playbook"
title: "Persistence and migrations"
description: "Flyway migrations, entity bases, immutable revisions, owner-scoped keys, currentness, deletion and queries."
tags: ["backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-22T07:06:52+00:00"}
x-language: "en"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D33", "resource": "/docs/decisions/d33.md", "title": "Approved data and API baseline"}, {"id": "RP10", "resource": "/report/research/rp10-data-api.md", "title": "Data and API design"}]
---

# Persistence and migrations

Schema meaning comes from [RP10 §1–2](../../report/research/rp10-data-api.md) and the ERDs. Flyway owns the schema; Hibernate only validates it.

## Migrations

- `V<n>__<verb>_<object>.sql`, one concern each. Never edit one that has left your machine; add another.
- `timestamptz` for instants. Reminders also keep the IANA zone and local time.
- Finite states are `text` with a `check` constraint using the contract's lowercase values. Native enums are harder to change.
- Sample data goes into a repeatable script in `db/dev`, which only the `dev` profile loads. Anything in `db/migration` reaches production on the next merge.
- Name constraints and indexes, and index only the query you are adding.
- Rolling back the app does not roll back the schema. Add first, switch, remove in a later release.
- Migrations and dumps use Neon's direct URL, not the `-pooler` one.

## Owner isolation in the database

Every private table has `owner_id` and `unique (owner_id, id)`. Links between private rows carry the owner in both foreign keys, so the database rejects a cross-owner link even when service code is wrong:

```sql
create table goal_evidence (
  owner_id uuid not null, goal_id uuid not null, evidence_id uuid not null,
  primary key (goal_id, evidence_id),
  foreign key (owner_id, goal_id)     references goal (owner_id, id),
  foreign key (owner_id, evidence_id) references evidence (owner_id, id)
);
```

Shared criteria are the exception: `criterion.owner_id` is null and everyone can read them once published. A private criterion lives in the same tables with its owner set and its versions in status `personal`, which no catalog query returns. Pass the reader to `findVisibleByIds`; it hides private criteria of anyone else.

## Heads and revisions

```java
@MappedSuperclass @EntityListeners(AuditingEntityListener.class)
public abstract class ImmutableEntity {            // revisions, decisions, disputes, selections
  @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7) private UUID id;
  @CreatedDate @Column(nullable = false, updatable = false) private Instant createdAt;
}
@MappedSuperclass
public abstract class BaseEntity extends ImmutableEntity {   // goal, evidence, action, reminder
  @LastModifiedDate @Column(nullable = false) private Instant updatedAt;
  @Version private long version;
}
```

- The head stores identity, state and `current_revision_id`. The revision stores content with `unique (entity_id, revision_no)` and is annotated `@Immutable`.
- Head and revision reference each other. The pointer column is nullable because Hibernate inserts the head before its first revision; the service sets it in the same transaction. Include the head ID in the pointer key so it cannot name another object's revision. See `V3__create_goal.sql`.
- Load the head with a write lock before appending. Two edits would otherwise compute the same `revision_no`, and the loser would fail on the unique key instead of getting `412`.
- Compare entities by ID with a constant class-based `hashCode`. Add `createdBy`/`updatedBy` where the actor is not already the owner, which means the catalog.
- Audit timestamps come from the injected `Clock`, truncated to microseconds. PostgreSQL drops nanoseconds, so an untruncated value differs between the create response and the next read.
- Reference other aggregates by UUID, not by association. Inside an aggregate, associations are `LAZY`; load what a response needs with a fetch join or projection.
- JSONB is for payloads that vary by task and carry a schema version, not for relations you must search.

## Provenance and currentness

- Record sources in join tables (`run_evidence`, `assessment_source`, `export_source`) indexed by source revision. Deletion walks them backwards, including through assessment → plan → review.
- At most one current result per goal and logical criterion: `criterion_result` has a unique index over its `current` rows. Lock the goal row before replacing one, so the index is a safety net and not the control flow. `CurrentnessService` marks results stale inside the edit's transaction.
- When an input changes, update dependents in the same transaction or have the read compare pinned revisions with current ones. Changing only availability affects plans, not evidence support.
- Support never changes when currentness does.

## Deletion

Write the marker, revoke reads and enqueue the purge in one transaction, then acknowledge. Every private read, replay, export download, run commit and email dispatch honors the marker. The marker keeps IDs and scope only. Purge covers revisions, spans, generated text, receipts and export files within 24 hours. Use real deletes for content: a soft-delete flag leaves the text behind.

## Queries

- Lists use keyset paging on `(updated_at desc, id desc)` with a matching `(owner_id, updated_at, id)` index. Fetch `limit + 1` to learn whether another page exists. Encode the cursor; a cursor that does not decode is `400`.
- Use JPA Specifications for optional filters, JPQL or HQL for fixed queries. HQL also covers `on conflict do nothing`, see `IdempotencyReceiptRepository`. Fall back to a native `@Query` only for syntax HQL lacks.
- `goal_event` is a view over every table that feeds the goal history. A new kind of event joins the view, not a new write. Changing a column it reads needs a migration that recreates it.
- Check the plan with `explain (analyze, buffers)` on W1-sized data before adding or keeping an index.
