create table if not exists test_sample (
    id         uuid        primary key,
    name       text        not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    version    bigint      not null
);
