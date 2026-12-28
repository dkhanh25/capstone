package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.validation.NonBlankText;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CriterionMapping(
        @NotNull List<@NotNull @Valid ProposalDraft> proposals,
        @NonBlankText String noMatchReason) {
}
