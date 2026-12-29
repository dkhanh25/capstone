package com.eterate.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.eterate.common.entity.WorkDraft;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface WorkDraftRepository extends JpaRepository<WorkDraft, UUID> {

    @Query("select draft from WorkDraft draft where draft.goalId = :goalId and draft.kind = REVIEW")
    Optional<WorkDraft> findReview(UUID goalId);

    @Query("select draft from WorkDraft draft where draft.actionId = :actionId and draft.kind = RESULT")
    Optional<WorkDraft> findResult(UUID actionId);

    @Query("""
            select draft from WorkDraft draft
            where draft.ownerId = :ownerId and draft.goalId = :goalId
              and (draft.updatedAt < :updatedAt or (draft.updatedAt = :updatedAt and draft.id < :id))
            order by draft.updatedAt desc, draft.id desc""")
    List<WorkDraft> findPageAfter(UUID ownerId, UUID goalId, Instant updatedAt, UUID id, Limit limit);

    @Modifying
    @Query("delete from WorkDraft draft where draft.id = :id and draft.ownerId = :ownerId")
    int discard(UUID id, UUID ownerId);

    @Modifying
    @Query("delete from WorkDraft draft where draft.goalId = :goalId and draft.kind = REVIEW")
    void deleteReview(UUID goalId);

    @Modifying
    @Query("delete from WorkDraft draft where draft.actionId = :actionId and draft.kind = RESULT")
    void deleteResult(UUID actionId);
}
