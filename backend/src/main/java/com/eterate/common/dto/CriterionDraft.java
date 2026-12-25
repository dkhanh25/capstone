package com.eterate.common.dto;

import java.util.List;
import java.util.UUID;

import com.eterate.common.validation.NonBlankText;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CriterionDraft(
        @NotNull UUID criterionVersionId,
        @NotNull @NonBlankText String explanation,
        @NotNull @NonBlankText String limitation,
        @NonBlankText String unresolvedQuestion,
        @NotNull List<@NotNull @Valid ConditionDraft> conditions) {
}
