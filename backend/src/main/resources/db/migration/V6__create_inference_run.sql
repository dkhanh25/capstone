create table inference_run (
    id               uuid        not null,
    owner_id         uuid        not null,
    goal_id          uuid        not null,
    goal_revision_id uuid        not null,
    task_kind        text        not null,
    method_version   text        not null,
    state            text        not null,
    reason           text,
    deadline_at      timestamptz not null,
    created_at       timestamptz not null,
    updated_at       timestamptz not null,
    version          bigint      not null,
    constraint pk_inference_run primary key (id),
    constraint uq_inference_run_owner unique (owner_id, id),
    constraint fk_inference_run_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_inference_run_goal_revision
        foreign key (goal_id, goal_revision_id) references goal_revision (goal_id, id),
    constraint ck_inference_run_task_kind check (task_kind in ('assessment')),
    constraint ck_inference_run_outcome check (
        (state in ('pending', 'succeeded') and reason is null)
        or (state = 'failed' and reason is not null and reason in
            ('timed_out', 'invalid_output', 'provider_refusal', 'provider_error', 'budget_exhausted'))
        or (state = 'canceled' and reason is not null and reason = 'canceled_by_owner'))
);

create index ix_inference_run_owner_pending on inference_run (owner_id, deadline_at) where state = 'pending';

create table run_evidence (
    owner_id             uuid not null,
    run_id               uuid not null,
    evidence_id          uuid not null,
    evidence_revision_id uuid not null,
    constraint pk_run_evidence primary key (run_id, evidence_revision_id),
    constraint fk_run_evidence_run foreign key (owner_id, run_id) references inference_run (owner_id, id),
    constraint fk_run_evidence_evidence foreign key (owner_id, evidence_id) references evidence (owner_id, id),
    constraint fk_run_evidence_revision
        foreign key (evidence_id, evidence_revision_id) references evidence_revision (evidence_id, id)
);

create table run_criterion (
    run_id               uuid not null,
    criterion_id         uuid not null,
    criterion_version_id uuid not null,
    constraint pk_run_criterion primary key (run_id, criterion_id),
    constraint fk_run_criterion_run foreign key (run_id) references inference_run (id),
    constraint fk_run_criterion_version
        foreign key (criterion_id, criterion_version_id) references criterion_version (criterion_id, id)
);

create table budget_period (
    period_start date           not null,
    reserved     numeric(14, 6) not null,
    constraint pk_budget_period primary key (period_start),
    constraint ck_budget_period_reserved check (reserved >= 0)
);

create table budget_reservation (
    run_id       uuid           not null,
    period_start date           not null,
    amount       numeric(14, 6) not null,
    constraint pk_budget_reservation primary key (run_id),
    constraint fk_budget_reservation_run foreign key (run_id) references inference_run (id),
    constraint fk_budget_reservation_period foreign key (period_start) references budget_period (period_start),
    constraint ck_budget_reservation_amount check (amount >= 0)
);

create table job (
    id                    uuid        not null,
    kind                  text        not null,
    state                 text        not null,
    run_id                uuid        not null,
    available_at          timestamptz not null,
    deadline_at           timestamptz not null,
    lease_until           timestamptz,
    claim_generation      integer     not null default 0,
    attempts              integer     not null default 0,
    origin_correlation_id uuid        not null,
    created_at            timestamptz not null,
    constraint pk_job primary key (id),
    constraint uq_job_run unique (run_id),
    constraint fk_job_run foreign key (run_id) references inference_run (id),
    constraint ck_job_kind check (kind in ('assessment')),
    constraint ck_job_state check (state in ('ready', 'claimed', 'done', 'dead'))
);
