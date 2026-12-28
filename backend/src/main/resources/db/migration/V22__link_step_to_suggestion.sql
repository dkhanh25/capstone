alter table action_revision
    add column suggestion_version_id uuid,
    add constraint fk_action_revision_suggestion
        foreign key (owner_id, suggestion_version_id) references suggestion_version (owner_id, id);

create index ix_action_revision_suggestion on action_revision (suggestion_version_id)
    where suggestion_version_id is not null;
