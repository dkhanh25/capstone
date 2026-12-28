package com.eterate.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.MappingProposal;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface MappingProposalRepository extends JpaRepository<MappingProposal, UUID> {

    @Query("""
            select proposal from MappingProposal proposal left join fetch proposal.latestDecision
            where proposal.mapping.id = :mappingId and proposal.id > :id
            order by proposal.id""")
    List<MappingProposal> findPageAfter(UUID mappingId, UUID id, Limit limit);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select proposal from MappingProposal proposal where proposal.id = :id and proposal.ownerId = :ownerId")
    Optional<MappingProposal> findForUpdate(UUID id, UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select proposal from MappingProposal proposal where proposal.id in :ids order by proposal.id")
    List<MappingProposal> lockForShare(Collection<UUID> ids);

    @Query("""
            select proposal from MappingProposal proposal join fetch proposal.latestDecision decision
            where proposal.mapping.goalId = :goalId and decision.id in :decisionIds""")
    List<MappingProposal> findByLatestDecisions(UUID goalId, Collection<UUID> decisionIds);

    @Query("""
            select proposal from MappingProposal proposal left join fetch proposal.latestDecision decision
            where proposal.mapping.goalId = :goalId and (decision is null or decision.choice = REJECT)
              and proposal.original.evidenceRevisionId in :evidenceRevisionIds
              and proposal.original.criterionVersionId in :criterionVersionIds""")
    List<MappingProposal> findUnreviewedOrRejected(UUID goalId, Collection<UUID> evidenceRevisionIds,
            Collection<UUID> criterionVersionIds);
}
