package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.FeedbackRating;

public record FeedbackResponse(UUID id, UUID suggestionId, UUID suggestionVersionId, FeedbackRating rating,
        String reason, Instant createdAt) {
}
