create table criterion_review (
    id                   uuid        not null,
    criterion_version_id uuid        not null,
    outcome              text        not null,
    reviewer_id          uuid        not null,
    reviewer_name        text        not null,
    reviewer_role        text        not null,
    note                 text        not null,
    created_at           timestamptz not null,
    constraint pk_criterion_review primary key (id),
    constraint uq_criterion_review_version unique (id, criterion_version_id),
    constraint fk_criterion_review_version foreign key (criterion_version_id) references criterion_version (id),
    constraint fk_criterion_review_reviewer foreign key (reviewer_id) references account (id),
    constraint ck_criterion_review_outcome check (outcome in ('approved', 'changes_requested'))
);

create index ix_criterion_review_version on criterion_review (criterion_version_id);
create index ix_criterion_review_reviewer on criterion_review (reviewer_id);

alter table criterion_version
    add column valid_review_id uuid,
    add column retired_at      timestamptz,
    add constraint fk_criterion_version_review
        foreign key (valid_review_id, id) references criterion_review (id, criterion_version_id),
    add constraint ck_criterion_version_retired check ((status = 'retired') = (retired_at is not null));
