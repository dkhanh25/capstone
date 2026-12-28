package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.enums.FeedbackRating;
import com.eterate.common.validation.NonBlankText;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record RateSuggestionRequest(
        @NotNull UUID suggestionVersionId,
        @JsonProperty(required = true) UUID expectedFeedbackId,
        @NotNull FeedbackRating rating,
        @JsonProperty(required = true) @NonBlankText String reason) {
}
