package com.eterate.common.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AssociationTarget(
        @NotNull UUID criterionVersionId,
        @NotNull String conditionRef,
        @NotNull UUID evidenceRevisionId,
        @NotNull @Min(0) Integer start,
        @NotNull @Min(1) Integer end) {
}
