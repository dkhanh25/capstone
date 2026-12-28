package com.eterate.repository;

import java.util.Collection;
import java.util.UUID;

import com.eterate.common.entity.CriterionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface CriterionResultRepository extends JpaRepository<CriterionResult, UUID> {

    @Modifying
    @Query("""
            update CriterionResult result set result.currentness = HISTORICAL
            where result.goalId = :goalId and result.criterionId in :criterionIds
              and result.currentness <> HISTORICAL""")
    int retire(UUID goalId, Collection<UUID> criterionIds);

    @Modifying
    @Query("""
            update CriterionResult result set result.currentness = STALE
            where result.currentness = CURRENT and result.assessment.id in (
                select assessment.id from Assessment assessment join assessment.run run join run.evidence used
                where used.evidenceId = :evidenceId)""")
    int markStaleByEvidence(UUID evidenceId);

    @Modifying
    @Query("""
            update CriterionResult result set result.currentness = STALE
            where result.currentness = CURRENT and result.criterionVersionId in :criterionVersionIds
              and result.assessment.id in (
                select assessment.id from Assessment assessment join assessment.run run join run.mappings pin
                where pin.proposalId = :proposalId)""")
    int markStaleByMapping(UUID proposalId, Collection<UUID> criterionVersionIds);

    @Modifying
    @Query("""
            update CriterionResult result set result.currentness = STALE
            where result.goalId = :goalId and result.currentness = CURRENT""")
    int markStaleByGoal(UUID goalId);

    @Modifying
    @Query("""
            update CriterionResult result set result.currentness = STALE
            where result.goalId = :goalId and result.currentness = CURRENT
              and result.criterionVersionId not in :targetVersionIds""")
    int markStaleOutside(UUID goalId, Collection<UUID> targetVersionIds);
}
