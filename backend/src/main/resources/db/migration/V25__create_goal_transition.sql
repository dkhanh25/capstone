create table goal_transition (
    id         uuid        not null,
    owner_id   uuid        not null,
    goal_id    uuid        not null,
    event      text        not null,
    created_at timestamptz not null,
    constraint pk_goal_transition primary key (id),
    constraint fk_goal_transition_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint ck_goal_transition_event check (event in ('pause', 'resume', 'close', 'reopen'))
);

create index ix_goal_transition_goal on goal_transition (goal_id);
