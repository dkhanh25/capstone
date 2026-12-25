create table action (
    id                  uuid        not null,
    owner_id            uuid        not null,
    goal_id             uuid        not null,
    state               text        not null,
    current_revision_id uuid,
    created_at          timestamptz not null,
    updated_at          timestamptz not null,
    version             bigint      not null,
    constraint pk_action primary key (id),
    constraint uq_action_owner unique (owner_id, id),
    constraint uq_action_goal unique (goal_id, id),
    constraint fk_action_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint ck_action_state check (state in
        ('planned', 'in_progress', 'blocked', 'paused', 'completed', 'skipped'))
);

create table action_revision (
    id                   uuid        not null,
    owner_id             uuid        not null,
    action_id            uuid        not null,
    revision_no          integer     not null,
    task                 text        not null,
    expected_output      text        not null,
    completion_condition text        not null,
    estimated_minutes    integer,
    created_at           timestamptz not null,
    constraint pk_action_revision primary key (id),
    constraint uq_action_revision_no unique (action_id, revision_no),
    constraint uq_action_revision_action unique (action_id, id),
    constraint fk_action_revision_action foreign key (owner_id, action_id) references action (owner_id, id),
    constraint ck_action_revision_minutes check (estimated_minutes > 0)
);

alter table action
    add constraint fk_action_current_revision
        foreign key (id, current_revision_id) references action_revision (action_id, id);

create table plan_revision (
    id          uuid        not null,
    owner_id    uuid        not null,
    goal_id     uuid        not null,
    revision_no integer     not null,
    created_at  timestamptz not null,
    constraint pk_plan_revision primary key (id),
    constraint uq_plan_revision_no unique (goal_id, revision_no),
    constraint uq_plan_revision_goal unique (goal_id, id),
    constraint fk_plan_revision_goal foreign key (owner_id, goal_id) references goal (owner_id, id)
);

create table plan_action (
    plan_revision_id   uuid    not null,
    position           integer not null,
    goal_id            uuid    not null,
    action_id          uuid    not null,
    action_revision_id uuid    not null,
    constraint pk_plan_action primary key (plan_revision_id, position),
    constraint uq_plan_action_action unique (plan_revision_id, action_id),
    constraint fk_plan_action_plan foreign key (goal_id, plan_revision_id) references plan_revision (goal_id, id),
    constraint fk_plan_action_action foreign key (goal_id, action_id) references action (goal_id, id),
    constraint fk_plan_action_revision
        foreign key (action_id, action_revision_id) references action_revision (action_id, id),
    constraint ck_plan_action_position check (position > 0)
);

create table goal_workspace (
    goal_id                  uuid not null,
    owner_id                 uuid not null,
    current_plan_revision_id uuid,
    constraint pk_goal_workspace primary key (goal_id),
    constraint fk_goal_workspace_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_goal_workspace_plan
        foreign key (goal_id, current_plan_revision_id) references plan_revision (goal_id, id)
);
