package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.validation.NonBlankText;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AssessmentDraft(
        @NotNull @NonBlankText String modelOrigin,
        @NotNull List<@NotNull @Valid CriterionDraft> criteria) {
}
