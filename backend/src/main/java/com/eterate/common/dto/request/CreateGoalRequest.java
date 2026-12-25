package com.eterate.common.dto.request;

import java.util.List;

import com.eterate.common.validation.NonBlankText;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateGoalRequest(
        @NotNull @NonBlankText String title,
        @JsonProperty(required = true) @NonBlankText String skillContext,
        @JsonProperty(required = true) @Min(1) Integer minutesPerSession,
        @NotNull List<@NotNull @Valid CriterionSelection> criteria) {
}
