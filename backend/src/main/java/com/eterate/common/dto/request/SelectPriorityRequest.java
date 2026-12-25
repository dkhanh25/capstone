package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.validation.NonBlankText;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record SelectPriorityRequest(
        @NotNull UUID gapId,
        @JsonProperty(required = true) UUID expectedPriorityId,
        @NotNull @NonBlankText String reason) {
}
