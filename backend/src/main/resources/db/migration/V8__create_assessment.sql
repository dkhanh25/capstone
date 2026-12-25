alter table inference_run
    add constraint uq_inference_run_goal unique (goal_id, id);

create table assessment (
    id           uuid        not null,
    owner_id     uuid        not null,
    goal_id      uuid        not null,
    run_id       uuid        not null,
    model_origin text        not null,
    created_at   timestamptz not null,
    constraint pk_assessment primary key (id),
    constraint uq_assessment_run unique (run_id),
    constraint uq_assessment_goal unique (goal_id, id),
    constraint fk_assessment_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_assessment_run foreign key (goal_id, run_id) references inference_run (goal_id, id)
);

create index ix_assessment_goal_created on assessment (goal_id, created_at, id);

create table criterion_result (
    id                   uuid        not null,
    assessment_id        uuid        not null,
    goal_id              uuid        not null,
    position             integer     not null,
    criterion_id         uuid        not null,
    criterion_version_id uuid        not null,
    support              text        not null,
    currentness          text        not null,
    explanation          text        not null,
    limitation           text        not null,
    unresolved_question  text,
    created_at           timestamptz not null,
    constraint pk_criterion_result primary key (id),
    constraint uq_criterion_result_criterion unique (assessment_id, criterion_id),
    constraint fk_criterion_result_assessment foreign key (goal_id, assessment_id) references assessment (goal_id, id),
    constraint fk_criterion_result_version
        foreign key (criterion_id, criterion_version_id) references criterion_version (criterion_id, id),
    constraint ck_criterion_result_support check (support in ('supported', 'partial', 'insufficient', 'conflicting')),
    constraint ck_criterion_result_currentness check (currentness in ('current', 'stale', 'historical'))
);

create unique index uq_criterion_result_current on criterion_result (goal_id, criterion_id)
    where currentness = 'current';

create table condition_result (
    id                  uuid        not null,
    criterion_result_id uuid        not null,
    position            integer     not null,
    condition_ref       text        not null,
    finding             text        not null,
    reason              text        not null,
    created_at          timestamptz not null,
    constraint pk_condition_result primary key (id),
    constraint uq_condition_result_ref unique (criterion_result_id, condition_ref),
    constraint fk_condition_result_criterion foreign key (criterion_result_id) references criterion_result (id),
    constraint ck_condition_result_finding check (finding in ('supported', 'missing', 'conflicting', 'unmet'))
);

create table condition_citation (
    condition_result_id  uuid    not null,
    position             integer not null,
    run_id               uuid    not null,
    evidence_revision_id uuid    not null,
    start_offset         integer not null,
    end_offset           integer not null,
    excerpt              text    not null,
    constraint pk_condition_citation primary key (condition_result_id, position),
    constraint fk_condition_citation_condition foreign key (condition_result_id) references condition_result (id),
    constraint fk_condition_citation_evidence
        foreign key (run_id, evidence_revision_id) references run_evidence (run_id, evidence_revision_id),
    constraint ck_condition_citation_range check (start_offset >= 0 and end_offset > start_offset)
);
