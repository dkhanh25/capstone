create table suggestion_feedback (
    id                    uuid        not null,
    owner_id              uuid        not null,
    suggestion_id         uuid        not null,
    suggestion_version_id uuid        not null,
    rating                text        not null,
    reason                text,
    created_at            timestamptz not null,
    constraint pk_suggestion_feedback primary key (id),
    constraint uq_suggestion_feedback_version unique (suggestion_version_id, id),
    constraint fk_suggestion_feedback_suggestion
        foreign key (owner_id, suggestion_id) references suggestion (owner_id, id),
    constraint fk_suggestion_feedback_version
        foreign key (suggestion_id, suggestion_version_id) references suggestion_version (suggestion_id, id),
    constraint ck_suggestion_feedback_rating check (
        rating in ('useful', 'not_useful') or (rating = 'withdrawn' and reason is null))
);

alter table suggestion_version
    add column latest_feedback_id uuid,
    add constraint fk_suggestion_version_latest_feedback
        foreign key (id, latest_feedback_id) references suggestion_feedback (suggestion_version_id, id);
