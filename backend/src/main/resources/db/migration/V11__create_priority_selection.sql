create table priority_selection (
    id                  uuid        not null,
    owner_id            uuid        not null,
    goal_id             uuid        not null,
    condition_result_id uuid        not null,
    reason              text        not null,
    created_at          timestamptz not null,
    constraint pk_priority_selection primary key (id),
    constraint uq_priority_selection_goal unique (goal_id, id),
    constraint fk_priority_selection_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_priority_selection_condition foreign key (condition_result_id) references condition_result (id)
);

alter table goal_workspace
    add column current_priority_id uuid,
    add constraint fk_goal_workspace_current_priority
        foreign key (goal_id, current_priority_id) references priority_selection (goal_id, id);
