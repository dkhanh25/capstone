alter table inference_run
    drop constraint ck_inference_run_task_kind,
    add constraint ck_inference_run_task_kind check (task_kind in ('assessment', 'mapping', 'plan'));

alter table job
    drop constraint ck_job_kind,
    add constraint ck_job_kind check (kind in ('assessment', 'mapping', 'plan'));

create table run_focus (
    id                 uuid        not null,
    owner_id           uuid        not null,
    goal_id            uuid        not null,
    run_id             uuid        not null,
    priority_id        uuid,
    action_id          uuid,
    action_revision_id uuid,
    minutes            integer     not null,
    created_at         timestamptz not null,
    constraint pk_run_focus primary key (id),
    constraint uq_run_focus_run unique (run_id),
    constraint fk_run_focus_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_run_focus_run foreign key (goal_id, run_id) references inference_run (goal_id, id),
    constraint fk_run_focus_priority foreign key (goal_id, priority_id) references priority_selection (goal_id, id),
    constraint fk_run_focus_action foreign key (goal_id, action_id) references action (goal_id, id),
    constraint fk_run_focus_action_revision
        foreign key (action_id, action_revision_id) references action_revision (action_id, id),
    constraint ck_run_focus_target check (
        num_nonnulls(priority_id, action_id) = 1 and (action_id is null) = (action_revision_id is null)),
    constraint ck_run_focus_minutes check (minutes > 0)
);

create table suggestion (
    id                  uuid        not null,
    owner_id            uuid        not null,
    goal_id             uuid        not null,
    condition_result_id uuid,
    action_id           uuid,
    latest_version_id   uuid,
    created_at          timestamptz not null,
    constraint pk_suggestion primary key (id),
    constraint uq_suggestion_owner unique (owner_id, id),
    constraint uq_suggestion_gap unique (condition_result_id),
    constraint uq_suggestion_action unique (action_id),
    constraint fk_suggestion_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_suggestion_gap foreign key (condition_result_id) references condition_result (id),
    constraint fk_suggestion_action foreign key (goal_id, action_id) references action (goal_id, id),
    constraint ck_suggestion_target check (num_nonnulls(condition_result_id, action_id) = 1)
);

create table suggestion_version (
    id                   uuid        not null,
    owner_id             uuid        not null,
    suggestion_id        uuid        not null,
    run_id               uuid        not null,
    version_no           integer     not null,
    base_revision_id     uuid,
    kind                 text        not null,
    task                 text        not null,
    expected_output      text        not null,
    completion_condition text        not null,
    estimated_minutes    integer     not null,
    reason               text        not null,
    model_origin         text        not null,
    created_at           timestamptz not null,
    constraint pk_suggestion_version primary key (id),
    constraint uq_suggestion_version_no unique (suggestion_id, version_no),
    constraint uq_suggestion_version_suggestion unique (suggestion_id, id),
    constraint uq_suggestion_version_owner unique (owner_id, id),
    constraint uq_suggestion_version_run unique (run_id),
    constraint fk_suggestion_version_suggestion
        foreign key (owner_id, suggestion_id) references suggestion (owner_id, id),
    constraint fk_suggestion_version_run foreign key (owner_id, run_id) references inference_run (owner_id, id),
    constraint fk_suggestion_version_base foreign key (base_revision_id) references action_revision (id),
    constraint ck_suggestion_version_kind check (kind in ('clarify', 'practice')),
    constraint ck_suggestion_version_minutes check (estimated_minutes > 0)
);

alter table suggestion
    add constraint fk_suggestion_latest_version
        foreign key (id, latest_version_id) references suggestion_version (suggestion_id, id);

create index ix_suggestion_goal on suggestion (goal_id, latest_version_id);

create table suggestion_source (
    suggestion_version_id uuid    not null,
    position              integer not null,
    criterion_version_id  uuid    not null,
    source_position       integer not null,
    constraint pk_suggestion_source primary key (suggestion_version_id, position),
    constraint fk_suggestion_source_version
        foreign key (suggestion_version_id) references suggestion_version (id),
    constraint fk_suggestion_source_source
        foreign key (criterion_version_id, source_position) references criterion_source (criterion_version_id, position)
);
