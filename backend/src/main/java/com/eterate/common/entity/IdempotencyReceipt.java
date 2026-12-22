package com.eterate.common.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@IdClass(IdempotencyReceiptId.class)
@Table(name = "idempotency_receipt")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IdempotencyReceipt {

    @Id
    private UUID actorId;

    @Id
    private String operation;

    @Id
    private String idempotencyKey;

    @Column(nullable = false, updatable = false)
    private String requestHash;

    private String responseBody;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public void storeResponse(String responseBody) {
        this.responseBody = responseBody;
    }
}
