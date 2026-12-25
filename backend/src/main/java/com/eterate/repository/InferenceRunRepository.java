package com.eterate.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.InferenceRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface InferenceRunRepository extends JpaRepository<InferenceRun, UUID> {

    Optional<InferenceRun> findByIdAndOwnerId(UUID id, UUID ownerId);

    @Query(value = "select id from account where id = :ownerId for no key update", nativeQuery = true)
    UUID lockOwner(UUID ownerId);

    @Query("""
            select run.deadlineAt from InferenceRun run
            where run.ownerId = :ownerId and run.state = PENDING and run.deadlineAt > :now
            order by run.deadlineAt""")
    List<Instant> findPendingDeadlines(UUID ownerId, Instant now);
}
