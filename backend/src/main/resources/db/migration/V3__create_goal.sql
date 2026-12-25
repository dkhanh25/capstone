create table account (
    id         uuid        not null,
    created_at timestamptz not null,
    constraint pk_account primary key (id)
);

alter table criterion_version
    add constraint uq_criterion_version_criterion unique (criterion_id, id);

create table goal (
    id                  uuid        not null,
    owner_id            uuid        not null,
    state               text        not null,
    current_revision_id uuid,
    created_at          timestamptz not null,
    updated_at          timestamptz not null,
    version             bigint      not null,
    constraint pk_goal primary key (id),
    constraint uq_goal_owner unique (owner_id, id),
    constraint fk_goal_owner foreign key (owner_id) references account (id),
    constraint ck_goal_state check (state in ('active', 'paused', 'closed'))
);

create index ix_goal_owner_updated on goal (owner_id, updated_at, id);

create table goal_revision (
    id                  uuid        not null,
    owner_id            uuid        not null,
    goal_id             uuid        not null,
    revision_no         integer     not null,
    title               text        not null,
    skill_context       text,
    minutes_per_session integer,
    created_at          timestamptz not null,
    constraint pk_goal_revision primary key (id),
    constraint uq_goal_revision_no unique (goal_id, revision_no),
    constraint uq_goal_revision_goal unique (goal_id, id),
    constraint fk_goal_revision_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint ck_goal_revision_minutes check (minutes_per_session > 0)
);

alter table goal
    add constraint fk_goal_current_revision
        foreign key (id, current_revision_id) references goal_revision (goal_id, id);

create table goal_criterion (
    goal_revision_id     uuid    not null,
    position             integer not null,
    criterion_id         uuid    not null,
    criterion_version_id uuid    not null,
    role                 text    not null,
    constraint pk_goal_criterion primary key (goal_revision_id, position),
    constraint uq_goal_criterion_criterion unique (goal_revision_id, criterion_id),
    constraint fk_goal_criterion_revision foreign key (goal_revision_id) references goal_revision (id),
    constraint fk_goal_criterion_version
        foreign key (criterion_id, criterion_version_id) references criterion_version (criterion_id, id),
    constraint ck_goal_criterion_role check (role in ('target', 'exploration'))
);
