package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.enums.TaskKind;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PlanRunRequest(
        @NotNull TaskKind taskKind,
        @NotNull UUID goalRevisionId,
        @NotNull @Valid PlanFocus focus,
        @JsonProperty(required = true) @Min(1) Integer availableMinutes) implements CreateRunRequest {
}
