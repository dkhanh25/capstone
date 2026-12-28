package com.eterate.common.dto.request;

import com.eterate.common.enums.ReviewOutcome;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;

public record ReviewCriterionRequest(
        @NotNull ReviewOutcome outcome,
        @NotNull @NonBlankText String reviewerRole,
        @NotNull @NonBlankText String note) {
}
