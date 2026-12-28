package com.eterate.common.entity;

import java.util.UUID;

import com.eterate.common.enums.FeedbackRating;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "suggestion_feedback")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SuggestionFeedback extends ImmutableEntity {

    @Column(nullable = false, updatable = false)
    private UUID ownerId;

    @Column(nullable = false, updatable = false)
    private UUID suggestionId;

    @Column(nullable = false, updatable = false)
    private UUID suggestionVersionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private FeedbackRating rating;

    private String reason;

    public SuggestionFeedback(SuggestionVersion version, FeedbackRating rating, String reason) {
        this.ownerId = version.getOwnerId();
        this.suggestionId = version.getSuggestion().getId();
        this.suggestionVersionId = version.getId();
        this.rating = rating;
        this.reason = reason;
    }
}
