package com.eterate.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.ConditionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ConditionResultRepository extends JpaRepository<ConditionResult, UUID> {

    String SELECT_GAP = """
            select condition from ConditionResult condition
                join fetch condition.criterionResult result join fetch result.assessment assessment
                join fetch assessment.run
            where assessment.ownerId = :ownerId and condition.finding <> SUPPORTED
            """;

    @Query(SELECT_GAP + "and condition.id = :id")
    Optional<ConditionResult> findGap(UUID id, UUID ownerId);

    @Query(SELECT_GAP + "and condition.id in :ids")
    List<ConditionResult> findGaps(Collection<UUID> ids, UUID ownerId);
}
