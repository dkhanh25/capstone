package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.enums.TaskDepth;
import com.eterate.common.validation.NonBlankText;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CriterionContent(
        @NotNull @NonBlankText String title,
        @JsonProperty(required = true) @NonBlankText String domain,
        @JsonProperty(required = true) TaskDepth taskDepth,
        @JsonProperty(required = true) @NonBlankText String goalContext,
        @NotNull List<@NotNull @Valid ConditionContent> conditions,
        @NotNull List<@NotNull @NonBlankText String> optionalEnrichments,
        @JsonProperty(required = true) @NonBlankText String acceptedEvidence,
        @JsonProperty(required = true) @NonBlankText String inferenceLimits,
        @JsonProperty(required = true) @Valid SupportAnchors supportAnchors,
        @NotNull List<@NotNull @Valid CriterionExample> examples,
        @NotNull List<@NotNull @NonBlankText String> prerequisites,
        @NotNull List<@NotNull @Valid SourceContent> sources,
        @JsonProperty(required = true) @NonBlankText String adaptationRationale) {
}
