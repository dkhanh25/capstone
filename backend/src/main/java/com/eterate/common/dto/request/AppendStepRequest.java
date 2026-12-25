package com.eterate.common.dto.request;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AppendStepRequest(
        @JsonProperty(required = true) UUID expectedPlanRevisionId,
        @NotNull @Valid StepDraft step) {
}
