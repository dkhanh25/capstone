alter table account
    add column email         text    not null,
    add column display_name  text    not null,
    add column password_hash text    not null,
    add column operator      boolean not null default false,
    add constraint uq_account_email unique (email);

create table account_registration (
    id              uuid        not null,
    email           text        not null,
    display_name    text        not null,
    password_hash   text        not null,
    token_hash      text        not null,
    link_expires_at timestamptz not null,
    created_at      timestamptz not null,
    constraint pk_account_registration primary key (id)
);

create index ix_account_registration_email on account_registration (email, created_at);

create table access_session (
    id                  uuid        not null,
    account_id          uuid        not null,
    token_hash          text        not null,
    idle_expires_at     timestamptz not null,
    absolute_expires_at timestamptz not null,
    created_at          timestamptz not null,
    constraint pk_access_session primary key (id),
    constraint uq_access_session_token unique (token_hash),
    constraint fk_access_session_account foreign key (account_id) references account (id),
    constraint ck_access_session_expiry check (idle_expires_at <= absolute_expires_at)
);

create index ix_access_session_account on access_session (account_id);

create table rate_limit_hit (
    id           uuid        not null,
    subject_hash text        not null,
    created_at   timestamptz not null,
    constraint pk_rate_limit_hit primary key (id)
);

create index ix_rate_limit_hit_subject on rate_limit_hit (subject_hash, created_at);
create index ix_rate_limit_hit_created on rate_limit_hit (created_at);
