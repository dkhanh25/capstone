create table reminder (
    id               uuid        not null,
    owner_id         uuid        not null,
    goal_id          uuid        not null,
    schedule_version integer     not null,
    state            text        not null,
    email_opt_in     boolean     not null,
    local_due_at     text,
    timezone         text,
    due_at           timestamptz,
    created_at       timestamptz not null,
    updated_at       timestamptz not null,
    version          bigint      not null,
    constraint pk_reminder primary key (id),
    constraint uq_reminder_owner unique (owner_id, id),
    constraint uq_reminder_goal unique (goal_id),
    constraint fk_reminder_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint ck_reminder_state check (state in ('enabled', 'paused', 'disabled')),
    constraint ck_reminder_version check (schedule_version >= 0),
    constraint ck_reminder_enabled_schedule check (
        state <> 'enabled' or (local_due_at is not null and timezone is not null and due_at is not null)),
    constraint ck_reminder_due_at check ((due_at is null) = (local_due_at is null or timezone is null))
);

create index ix_reminder_owner_enabled_due on reminder (owner_id, due_at, id) where state = 'enabled';

insert into reminder (id, owner_id, goal_id, schedule_version, state, email_opt_in, created_at, updated_at, version)
select gen_random_uuid(), owner_id, id, 0, 'disabled', false, created_at, created_at, 0
from goal;

create table reminder_delivery (
    id               uuid        not null,
    owner_id         uuid        not null,
    reminder_id      uuid        not null,
    schedule_version integer     not null,
    due_at           timestamptz not null,
    channel          text        not null,
    state            text        not null,
    available_at     timestamptz not null,
    lease_until      timestamptz,
    claim_generation integer     not null default 0,
    attempts         integer     not null default 0,
    created_at       timestamptz not null,
    updated_at       timestamptz not null,
    version          bigint      not null,
    constraint pk_reminder_delivery primary key (id),
    constraint uq_reminder_delivery_owner unique (owner_id, id),
    constraint uq_reminder_delivery_logical unique (reminder_id, schedule_version, due_at, channel),
    constraint fk_reminder_delivery_reminder foreign key (owner_id, reminder_id) references reminder (owner_id, id),
    constraint ck_reminder_delivery_version check (schedule_version >= 1),
    constraint ck_reminder_delivery_channel check (channel in ('email')),
    constraint ck_reminder_delivery_state check (
        state in ('pending', 'submitted', 'failed', 'unknown', 'suppressed'))
);

create index ix_reminder_delivery_list on reminder_delivery (reminder_id, due_at desc, id desc);
create index ix_reminder_delivery_pending on reminder_delivery (available_at, id) where state = 'pending';

create table reminder_delivery_attempt (
    id           uuid        not null,
    owner_id     uuid        not null,
    delivery_id  uuid        not null,
    attempt_no   integer     not null,
    outcome      text        not null,
    failure_code text,
    created_at   timestamptz not null,
    constraint pk_reminder_delivery_attempt primary key (id),
    constraint uq_reminder_delivery_attempt_no unique (delivery_id, attempt_no),
    constraint fk_reminder_delivery_attempt_delivery
        foreign key (owner_id, delivery_id) references reminder_delivery (owner_id, id),
    constraint ck_reminder_delivery_attempt_outcome check (outcome in ('submitted', 'failed', 'unknown'))
);

create index ix_goal_review_goal_created on goal_review (goal_id, created_at desc);
