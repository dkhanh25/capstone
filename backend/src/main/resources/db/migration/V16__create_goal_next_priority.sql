create table goal_next_priority (
    goal_id     uuid    not null,
    position    integer not null,
    priority_id uuid    not null,
    constraint pk_goal_next_priority primary key (goal_id, position),
    constraint fk_goal_next_priority_workspace foreign key (goal_id) references goal_workspace (goal_id),
    constraint fk_goal_next_priority_priority
        foreign key (goal_id, priority_id) references priority_selection (goal_id, id),
    constraint ck_goal_next_priority_position check (position > 0)
);
