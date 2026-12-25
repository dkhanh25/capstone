package com.eterate.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.InferenceRun;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface InferenceRunRepository extends JpaRepository<InferenceRun, UUID> {

    Optional<InferenceRun> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);

    @Query(value = "select id from account where id = :ownerId for no key update", nativeQuery = true)
    UUID lockOwner(UUID ownerId);

    @Query("""
            select run.deadlineAt from InferenceRun run
            where run.ownerId = :ownerId and run.state = PENDING and run.deadlineAt > :now
            order by run.deadlineAt""")
    List<Instant> findPendingDeadlines(UUID ownerId, Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select run from InferenceRun run where run.id = :id and run.state = PENDING")
    Optional<InferenceRun> lockPending(UUID id);

    @Modifying
    @Query("""
            update versioned InferenceRun run
            set run.state = FAILED, run.reason = TIMED_OUT, run.updatedAt = :now
            where run.state = PENDING and run.deadlineAt <= :now""")
    int expireOverdue(Instant now);
}
