alter table assessment
    add constraint uq_assessment_owner unique (owner_id, id);

create table assessment_dispute (
    id            uuid        not null,
    owner_id      uuid        not null,
    assessment_id uuid        not null,
    reason        text        not null,
    review_target text        not null,
    created_at    timestamptz not null,
    constraint pk_assessment_dispute primary key (id),
    constraint fk_assessment_dispute_assessment
        foreign key (owner_id, assessment_id) references assessment (owner_id, id),
    constraint ck_assessment_dispute_target check (review_target in ('evidence', 'mapping'))
);

create index ix_assessment_dispute_assessment on assessment_dispute (assessment_id, created_at);
