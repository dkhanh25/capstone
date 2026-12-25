package com.eterate.common.dto.request;

import com.eterate.common.enums.ReviewTarget;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;

public record CreateDisputeRequest(@NotNull @NonBlankText String reason, @NotNull ReviewTarget reviewTarget) {
}
