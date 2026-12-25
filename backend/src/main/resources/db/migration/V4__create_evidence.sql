create table evidence (
    id                  uuid        not null,
    owner_id            uuid        not null,
    source_kind         text        not null,
    current_revision_id uuid,
    created_at          timestamptz not null,
    updated_at          timestamptz not null,
    version             bigint      not null,
    constraint pk_evidence primary key (id),
    constraint uq_evidence_owner unique (owner_id, id),
    constraint fk_evidence_owner foreign key (owner_id) references account (id),
    constraint ck_evidence_source_kind check (source_kind in
        ('project', 'coursework', 'practice', 'note', 'task_response', 'reflection', 'reported_opinion'))
);

create table evidence_revision (
    id            uuid        not null,
    owner_id      uuid        not null,
    evidence_id   uuid        not null,
    revision_no   integer     not null,
    title         text        not null,
    text          text        not null,
    contribution  text,
    source_ref    text,
    reference_url text,
    observed_at   date,
    created_at    timestamptz not null,
    constraint pk_evidence_revision primary key (id),
    constraint uq_evidence_revision_no unique (evidence_id, revision_no),
    constraint uq_evidence_revision_evidence unique (evidence_id, id),
    constraint fk_evidence_revision_evidence
        foreign key (owner_id, evidence_id) references evidence (owner_id, id)
);

alter table evidence
    add constraint fk_evidence_current_revision
        foreign key (id, current_revision_id) references evidence_revision (evidence_id, id);

create table goal_evidence (
    owner_id    uuid not null,
    goal_id     uuid not null,
    evidence_id uuid not null,
    constraint pk_goal_evidence primary key (goal_id, evidence_id),
    constraint fk_goal_evidence_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_goal_evidence_evidence foreign key (owner_id, evidence_id) references evidence (owner_id, id)
);
