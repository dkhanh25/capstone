create table run_mapping (
    owner_id    uuid not null,
    run_id      uuid not null,
    proposal_id uuid not null,
    decision_id uuid,
    constraint pk_run_mapping primary key (run_id, proposal_id),
    constraint fk_run_mapping_run foreign key (owner_id, run_id) references inference_run (owner_id, id),
    constraint fk_run_mapping_proposal foreign key (owner_id, proposal_id) references mapping_proposal (owner_id, id),
    constraint fk_run_mapping_decision
        foreign key (proposal_id, decision_id) references mapping_decision (proposal_id, id)
);

create index ix_run_mapping_proposal on run_mapping (proposal_id);

alter table condition_citation
    add column mapping_status text not null default 'direct',
    add column mapping_decision_id uuid,
    add constraint fk_condition_citation_decision
        foreign key (mapping_decision_id) references mapping_decision (id),
    add constraint ck_condition_citation_mapping check (
        mapping_status in ('reviewed', 'provisional', 'direct')
        and (mapping_status = 'reviewed') = (mapping_decision_id is not null));
