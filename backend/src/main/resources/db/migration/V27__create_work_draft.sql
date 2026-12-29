create table work_draft (
    id         uuid        not null,
    owner_id   uuid        not null,
    goal_id    uuid        not null,
    kind       text        not null,
    action_id  uuid,
    text       text        not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version    bigint      not null,
    constraint pk_work_draft primary key (id),
    constraint fk_work_draft_goal foreign key (owner_id, goal_id) references goal (owner_id, id),
    constraint fk_work_draft_action foreign key (goal_id, action_id) references action (goal_id, id),
    constraint ck_work_draft_kind check (kind in ('review', 'result')),
    constraint ck_work_draft_action check (kind = 'review' or action_id is not null)
);

create unique index uq_work_draft_review on work_draft (goal_id) where kind = 'review';
create unique index uq_work_draft_result on work_draft (action_id) where kind = 'result';
create index ix_work_draft_goal on work_draft (goal_id, updated_at, id);
