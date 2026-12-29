alter table criterion
    alter column code drop not null,
    add column owner_id    uuid,
    add column archived_at timestamptz,
    add constraint fk_criterion_owner foreign key (owner_id) references account (id),
    add constraint ck_criterion_identity check ((owner_id is null) = (code is not null)),
    add constraint ck_criterion_archived check (archived_at is null or owner_id is not null);

create index ix_criterion_owner on criterion (owner_id) where owner_id is not null;

alter table criterion_version
    add column declared_sources jsonb not null default '[]',
    drop constraint ck_criterion_version_status,
    drop constraint ck_criterion_version_complete,
    add constraint ck_criterion_version_status check (status in ('draft', 'published', 'retired', 'personal')),
    add constraint ck_criterion_version_complete check (
        status in ('draft', 'personal')
        or num_nulls(domain, task_depth, goal_context, accepted_evidence, inference_limits,
                     support_anchors, adaptation_rationale, published_at) = 0
    );
