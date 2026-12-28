create table mapping_decision (
    id                   uuid        not null,
    owner_id             uuid        not null,
    proposal_id          uuid        not null,
    run_id               uuid        not null,
    choice               text        not null,
    reason               text,
    criterion_version_id uuid,
    condition_ref        text,
    evidence_revision_id uuid,
    start_offset         integer,
    end_offset           integer,
    excerpt              text,
    created_at           timestamptz not null,
    constraint pk_mapping_decision primary key (id),
    constraint uq_mapping_decision_proposal unique (proposal_id, id),
    constraint fk_mapping_decision_proposal
        foreign key (owner_id, run_id, proposal_id) references mapping_proposal (owner_id, run_id, id),
    constraint fk_mapping_decision_criterion
        foreign key (run_id, criterion_version_id) references run_criterion (run_id, criterion_version_id),
    constraint fk_mapping_decision_condition
        foreign key (criterion_version_id, condition_ref) references criterion_condition (criterion_version_id, ref),
    constraint fk_mapping_decision_evidence
        foreign key (run_id, evidence_revision_id) references run_evidence (run_id, evidence_revision_id),
    constraint ck_mapping_decision_choice check (choice in ('confirm', 'correct', 'reject')),
    constraint ck_mapping_decision_association check (
        num_nonnulls(criterion_version_id, condition_ref, evidence_revision_id, start_offset, end_offset, excerpt)
            = case when choice = 'reject' then 0 else 6 end),
    constraint ck_mapping_decision_range check (start_offset >= 0 and end_offset > start_offset)
);

alter table mapping_proposal
    add column latest_decision_id uuid,
    add constraint fk_mapping_proposal_latest_decision
        foreign key (id, latest_decision_id) references mapping_decision (proposal_id, id);
