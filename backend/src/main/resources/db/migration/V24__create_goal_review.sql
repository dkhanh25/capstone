create table goal_review (
    id                   uuid        not null,
    owner_id             uuid        not null,
    goal_id              uuid        not null,
    plan_revision_id     uuid,
    action_id            uuid,
    observation          text        not null,
    reflection           text,
    obstacles            text,
    evidence_id          uuid,
    evidence_revision_id uuid,
    next_choice          text        not null,
    next_reason          text,
    created_at           timestamptz not null,
    constraint pk_goal_review primary key (id),
    constraint uq_goal_review_goal unique (goal_id, id),
    constraint fk_goal_review_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_goal_review_plan foreign key (goal_id, plan_revision_id) references plan_revision (goal_id, id),
    constraint fk_goal_review_action foreign key (goal_id, action_id) references action (goal_id, id),
    constraint fk_goal_review_evidence foreign key (owner_id, evidence_id) references evidence (owner_id, id),
    constraint fk_goal_review_evidence_revision
        foreign key (evidence_id, evidence_revision_id) references evidence_revision (evidence_id, id),
    constraint ck_goal_review_evidence check ((evidence_id is null) = (evidence_revision_id is null)),
    constraint ck_goal_review_observation check (observation in
        ('not_started', 'in_progress', 'blocked', 'paused', 'skipped', 'completed')),
    constraint ck_goal_review_next_choice check (next_choice in
        ('keep_plan', 'revise_plan', 'clarify', 'pause', 'reassess'))
);

create table goal_review_result (
    goal_review_id uuid not null,
    result_id      uuid not null,
    constraint pk_goal_review_result primary key (goal_review_id, result_id),
    constraint fk_goal_review_result_review foreign key (goal_review_id) references goal_review (id),
    constraint fk_goal_review_result_result foreign key (result_id) references action_result (id)
);

alter table goal_workspace
    add column revising_review_id uuid,
    add constraint fk_goal_workspace_review
        foreign key (goal_id, revising_review_id) references goal_review (goal_id, id);

alter table plan_revision
    add column review_id uuid,
    add constraint fk_plan_revision_review foreign key (goal_id, review_id) references goal_review (goal_id, id);
