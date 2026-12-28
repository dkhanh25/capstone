create table action_result (
    id                   uuid        not null,
    owner_id             uuid        not null,
    action_id            uuid        not null,
    action_revision_id   uuid        not null,
    note                 text,
    evidence_id          uuid,
    evidence_revision_id uuid,
    created_at           timestamptz not null,
    constraint pk_action_result primary key (id),
    constraint uq_action_result_action unique (action_id, id),
    constraint fk_action_result_action foreign key (owner_id, action_id) references action (owner_id, id),
    constraint fk_action_result_revision
        foreign key (action_id, action_revision_id) references action_revision (action_id, id),
    constraint fk_action_result_evidence foreign key (owner_id, evidence_id) references evidence (owner_id, id),
    constraint fk_action_result_evidence_revision
        foreign key (evidence_id, evidence_revision_id) references evidence_revision (evidence_id, id),
    constraint ck_action_result_evidence check ((evidence_id is null) = (evidence_revision_id is null)),
    constraint ck_action_result_content check (note is not null or evidence_revision_id is not null)
);

create table action_transition (
    id         uuid        not null,
    owner_id   uuid        not null,
    action_id  uuid        not null,
    event      text        not null,
    from_state text        not null,
    to_state   text        not null,
    reason     text,
    result_id  uuid,
    created_at timestamptz not null,
    constraint pk_action_transition primary key (id),
    constraint fk_action_transition_action foreign key (owner_id, action_id) references action (owner_id, id),
    constraint fk_action_transition_result
        foreign key (action_id, result_id) references action_result (action_id, id),
    constraint ck_action_transition_event check (event in
        ('start', 'block', 'continue', 'pause', 'resume', 'complete', 'skip', 'reopen')),
    constraint ck_action_transition_result check ((event = 'complete') = (result_id is not null))
);

alter table action
    add column state_reason text,
    add column paused_from text,
    add column latest_result_id uuid,
    add constraint fk_action_latest_result
        foreign key (id, latest_result_id) references action_result (action_id, id),
    add constraint ck_action_paused_from check (
        (state = 'paused') = (paused_from is not null)
        and (paused_from is null or paused_from in ('planned', 'in_progress', 'blocked')));
