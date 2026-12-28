package com.eterate.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.EvidenceRevision;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EvidenceRevisionRepository extends JpaRepository<EvidenceRevision, UUID> {

    @Query("""
            select revision from EvidenceRevision revision
                join Evidence evidence on evidence.id = revision.evidenceId join evidence.goalLinks link
            where revision.id = :id and evidence.ownerId = :ownerId and link.goalId = :goalId""")
    Optional<EvidenceRevision> findInGoal(UUID id, UUID ownerId, UUID goalId);

    int countByOwnerIdAndIdIn(UUID ownerId, Collection<UUID> ids);

    @Query("""
            select revision from EvidenceRevision revision
            where revision.ownerId = :ownerId and revision.evidenceId = :evidenceId
              and revision.revisionNo < :revisionNo
            order by revision.revisionNo desc""")
    List<EvidenceRevision> findPageBefore(UUID ownerId, UUID evidenceId, int revisionNo, Limit limit);
}
