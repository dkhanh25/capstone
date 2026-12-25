create table criterion (
    id         uuid        not null,
    code       text        not null,
    created_at timestamptz not null,
    constraint pk_criterion primary key (id),
    constraint uq_criterion_code unique (code)
);

create table criterion_version (
    id                   uuid        not null,
    criterion_id         uuid        not null,
    version_no           integer     not null,
    version_label        text        not null,
    status               text        not null,
    title                text        not null,
    domain               text,
    task_depth           text,
    goal_context         text,
    optional_enrichments jsonb       not null,
    accepted_evidence    text,
    inference_limits     text,
    support_anchors      jsonb,
    examples             jsonb       not null,
    prerequisites        jsonb       not null,
    adaptation_rationale text,
    published_at         timestamptz,
    created_at           timestamptz not null,
    updated_at           timestamptz not null,
    version              bigint      not null,
    constraint pk_criterion_version primary key (id),
    constraint uq_criterion_version_no unique (criterion_id, version_no),
    constraint uq_criterion_version_label unique (criterion_id, version_label),
    constraint fk_criterion_version_criterion foreign key (criterion_id) references criterion (id),
    constraint ck_criterion_version_status check (status in ('draft', 'published', 'retired')),
    constraint ck_criterion_version_task_depth check (task_depth in ('D1', 'D2', 'D3')),
    constraint ck_criterion_version_complete check (
        status = 'draft'
        or num_nulls(domain, task_depth, goal_context, accepted_evidence, inference_limits,
                     support_anchors, adaptation_rationale, published_at) = 0
    )
);

create table criterion_condition (
    criterion_version_id uuid    not null,
    position             integer not null,
    ref                  text    not null,
    title                text    not null,
    text                 text    not null,
    constraint pk_criterion_condition primary key (criterion_version_id, position),
    constraint uq_criterion_condition_ref unique (criterion_version_id, ref),
    constraint fk_criterion_condition_version foreign key (criterion_version_id) references criterion_version (id)
);

create table criterion_source (
    criterion_version_id uuid    not null,
    position             integer not null,
    title                text    not null,
    url                  text,
    version              text,
    accessed_on          date,
    locator              text    not null,
    claim                text    not null,
    reuse_status         text    not null,
    constraint pk_criterion_source primary key (criterion_version_id, position),
    constraint fk_criterion_source_version foreign key (criterion_version_id) references criterion_version (id),
    constraint ck_criterion_source_claim check (claim in ('source_backed', 'local_adaptation'))
);
