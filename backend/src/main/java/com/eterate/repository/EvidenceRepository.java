package com.eterate.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.dto.EvidenceRow;
import com.eterate.common.dto.GoalEvidenceCount;
import com.eterate.common.entity.Evidence;
import com.eterate.common.enums.SourceKind;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface EvidenceRepository extends JpaRepository<Evidence, UUID> {

    String IN_USE = """
            (case when exists (
                select 1 from CriterionResult result join result.assessment assessment join assessment.run run
                    join run.evidence used
                where result.goalId = :goalId and result.currentness = CURRENT and used.evidenceId = evidence.id)
            then true else false end)""";

    Optional<Evidence> findByIdAndOwnerId(UUID id, UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select evidence from Evidence evidence where evidence.id = :id and evidence.ownerId = :ownerId")
    Optional<Evidence> findForUpdate(UUID id, UUID ownerId);

    @Query("""
            select new com.eterate.common.dto.EvidenceRow(evidence.id, evidence.sourceKind, evidence.version,
                revision.id, revision.revisionNo, revision.title, evidence.updatedAt,
            """ + IN_USE + """
            )
            from Evidence evidence join evidence.currentRevision revision join evidence.goalLinks link
            where evidence.ownerId = :ownerId and link.goalId = :goalId and evidence.sourceKind in :sourceKinds
              and (:inUse is null or :inUse =
            """ + IN_USE + """
            )
              and (evidence.updatedAt < :updatedAt or (evidence.updatedAt = :updatedAt and evidence.id < :id))
            order by evidence.updatedAt desc, evidence.id desc""")
    List<EvidenceRow> findPageAfter(UUID ownerId, UUID goalId, Collection<SourceKind> sourceKinds, Boolean inUse,
            Instant updatedAt, UUID id, Limit limit);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("""
            select evidence from Evidence evidence
            where evidence.ownerId = :ownerId and evidence.id in :ids order by evidence.id""")
    List<Evidence> lockForShare(UUID ownerId, Collection<UUID> ids);

    @Query("""
            select evidence from Evidence evidence join evidence.goalLinks link
            where evidence.ownerId = :ownerId and link.goalId = :goalId
              and evidence.currentRevision.id in :revisionIds""")
    List<Evidence> findByCurrentRevisions(UUID ownerId, UUID goalId, Collection<UUID> revisionIds);

    @Query("""
            select new com.eterate.common.dto.GoalEvidenceCount(link.goalId, count(evidence))
            from Evidence evidence join evidence.goalLinks link
            where evidence.ownerId = :ownerId and link.goalId in :goalIds
            group by link.goalId""")
    List<GoalEvidenceCount> countByGoal(UUID ownerId, Collection<UUID> goalIds);
}
