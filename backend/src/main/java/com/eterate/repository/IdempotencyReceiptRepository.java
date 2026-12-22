package com.eterate.repository;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.entity.IdempotencyReceipt;
import com.eterate.common.entity.IdempotencyReceiptId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface IdempotencyReceiptRepository extends JpaRepository<IdempotencyReceipt, IdempotencyReceiptId> {

    @Modifying
    @Query("""
            insert into IdempotencyReceipt (actorId, operation, idempotencyKey, requestHash, createdAt)
            values (:actorId, :operation, :idempotencyKey, :requestHash, :createdAt)
            on conflict do nothing""")
    int insertIfAbsent(UUID actorId, String operation, String idempotencyKey, String requestHash, Instant createdAt);
}
