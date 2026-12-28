package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.enums.MappingChoice;
import com.eterate.common.validation.NonBlankText;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record DecideMappingRequest(
        @JsonProperty(required = true) UUID expectedDecisionId,
        @NotNull MappingChoice choice,
        @JsonProperty(required = true) @NonBlankText String reason,
        @JsonProperty(required = true) @Valid AssociationTarget correction) {
}
