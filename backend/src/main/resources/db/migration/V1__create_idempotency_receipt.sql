create table idempotency_receipt (
    actor_id        uuid        not null,
    operation       text        not null,
    idempotency_key text        not null,
    request_hash    text        not null,
    response_body   text,
    created_at      timestamptz not null,
    constraint pk_idempotency_receipt primary key (actor_id, operation, idempotency_key)
);
