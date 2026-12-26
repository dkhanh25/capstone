create table account_recovery (
    id              uuid        not null,
    account_id      uuid        not null,
    token_hash      text        not null,
    link_expires_at timestamptz not null,
    created_at      timestamptz not null,
    constraint pk_account_recovery primary key (id),
    constraint fk_account_recovery_account foreign key (account_id) references account (id)
);

create index ix_account_recovery_account on account_recovery (account_id);
