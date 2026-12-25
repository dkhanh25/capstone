package com.eterate.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.Assessment;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {

    Optional<Assessment> findByIdAndOwnerId(UUID id, UUID ownerId);

    @Query("""
            select assessment from Assessment assessment join fetch assessment.run
            where assessment.ownerId = :ownerId and assessment.goalId = :goalId
              and (assessment.createdAt < :createdAt
                or (assessment.createdAt = :createdAt and assessment.id < :id))
            order by assessment.createdAt desc, assessment.id desc""")
    List<Assessment> findPageAfter(UUID ownerId, UUID goalId, Instant createdAt, UUID id, Limit limit);

    @Query("select assessment from Assessment assessment where assessment.run.id = :runId")
    Optional<Assessment> findByRun(UUID runId);
}
