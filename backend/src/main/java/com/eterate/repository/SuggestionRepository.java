package com.eterate.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.RunFocus;
import com.eterate.common.entity.Suggestion;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface SuggestionRepository extends JpaRepository<Suggestion, UUID> {

    @Query("select suggestion from Suggestion suggestion where suggestion.gap.id = :gapId")
    Optional<Suggestion> findByGap(UUID gapId);

    @Query("select suggestion from Suggestion suggestion where suggestion.action.id = :actionId")
    Optional<Suggestion> findByAction(UUID actionId);

    default Optional<Suggestion> findByFocus(RunFocus focus) {
        return focus.getAction() == null
                ? findByGap(focus.getPriority().getGap().getId())
                : findByAction(focus.getAction().getId());
    }

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select suggestion from Suggestion suggestion where suggestion.id = :id and suggestion.ownerId = :ownerId")
    Optional<Suggestion> findForUpdate(UUID id, UUID ownerId);

    @Query("""
            select suggestion from Suggestion suggestion join fetch suggestion.latestVersion version
                left join fetch version.latestFeedback left join fetch suggestion.action
                left join fetch suggestion.gap gap left join fetch gap.criterionResult result
                left join fetch result.assessment assessment left join fetch assessment.run
            where suggestion.ownerId = :ownerId and suggestion.goalId = :goalId and version.id < :versionId
            order by version.id desc""")
    List<Suggestion> findPageBefore(UUID ownerId, UUID goalId, UUID versionId, Limit limit);
}
