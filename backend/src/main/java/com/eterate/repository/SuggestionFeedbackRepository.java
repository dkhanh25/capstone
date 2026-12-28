package com.eterate.repository;

import java.util.UUID;

import com.eterate.common.entity.SuggestionFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SuggestionFeedbackRepository extends JpaRepository<SuggestionFeedback, UUID> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update SuggestionFeedback feedback set feedback.reason = null
            where feedback.suggestionVersionId = :versionId and feedback.reason is not null""")
    int eraseReasons(UUID versionId);
}
