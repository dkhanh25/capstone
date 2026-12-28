alter table inference_run
    drop constraint ck_inference_run_task_kind,
    add constraint ck_inference_run_task_kind check (task_kind in ('assessment', 'mapping'));

alter table job
    drop constraint ck_job_kind,
    add constraint ck_job_kind check (kind in ('assessment', 'mapping'));

alter table run_criterion
    add constraint uq_run_criterion_version unique (run_id, criterion_version_id);

create table evidence_mapping (
    id              uuid        not null,
    owner_id        uuid        not null,
    goal_id         uuid        not null,
    run_id          uuid        not null,
    model_origin    text        not null,
    no_match_reason text,
    created_at      timestamptz not null,
    constraint pk_evidence_mapping primary key (id),
    constraint uq_evidence_mapping_run unique (run_id),
    constraint uq_evidence_mapping_owner unique (owner_id, run_id, id),
    constraint fk_evidence_mapping_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_evidence_mapping_run foreign key (goal_id, run_id) references inference_run (goal_id, id)
);

create table mapping_proposal (
    id                   uuid        not null,
    owner_id             uuid        not null,
    mapping_id           uuid        not null,
    run_id               uuid        not null,
    criterion_version_id uuid        not null,
    condition_ref        text        not null,
    evidence_revision_id uuid        not null,
    start_offset         integer     not null,
    end_offset           integer     not null,
    excerpt              text        not null,
    reason               text        not null,
    created_at           timestamptz not null,
    constraint pk_mapping_proposal primary key (id),
    constraint uq_mapping_proposal_owner unique (owner_id, id),
    constraint uq_mapping_proposal_run unique (owner_id, run_id, id),
    constraint fk_mapping_proposal_mapping
        foreign key (owner_id, run_id, mapping_id) references evidence_mapping (owner_id, run_id, id),
    constraint fk_mapping_proposal_criterion
        foreign key (run_id, criterion_version_id) references run_criterion (run_id, criterion_version_id),
    constraint fk_mapping_proposal_condition
        foreign key (criterion_version_id, condition_ref) references criterion_condition (criterion_version_id, ref),
    constraint fk_mapping_proposal_evidence
        foreign key (run_id, evidence_revision_id) references run_evidence (run_id, evidence_revision_id),
    constraint ck_mapping_proposal_range check (start_offset >= 0 and end_offset > start_offset)
);

create index ix_mapping_proposal_mapping on mapping_proposal (mapping_id, id);
