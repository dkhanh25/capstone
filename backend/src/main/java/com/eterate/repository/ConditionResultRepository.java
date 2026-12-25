package com.eterate.repository;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.ConditionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ConditionResultRepository extends JpaRepository<ConditionResult, UUID> {

    @Query("""
            select condition from ConditionResult condition
                join fetch condition.criterionResult result join fetch result.assessment assessment
                join fetch assessment.run
            where condition.id = :id and assessment.ownerId = :ownerId and condition.finding <> SUPPORTED""")
    Optional<ConditionResult> findGap(UUID id, UUID ownerId);
}
