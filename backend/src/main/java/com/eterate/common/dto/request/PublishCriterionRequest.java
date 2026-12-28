package com.eterate.common.dto.request;

import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;

public record PublishCriterionRequest(@NotNull @NonBlankText String reviewId) {
}
