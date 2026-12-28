package com.eterate.common.dto;

import java.util.UUID;

import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;

public record ProposalDraft(
        @NotNull UUID criterionVersionId,
        @NotNull String conditionRef,
        @NotNull UUID evidenceRevisionId,
        int start,
        int end,
        @NotNull @NonBlankText String reason) {
}
