alter table action
    add column source_priority_id uuid,
    add constraint fk_action_source_priority
        foreign key (goal_id, source_priority_id) references priority_selection (goal_id, id);
