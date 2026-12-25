package com.eterate.common.dto.request;

import com.eterate.common.enums.SourceKind;
import com.eterate.common.validation.EvidenceText;
import com.eterate.common.validation.NonBlankText;
import com.eterate.common.validation.ObservedDate;
import com.eterate.common.validation.ReferenceUrl;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record CreateEvidenceRequest(
        @NotNull SourceKind sourceKind,
        @NotNull @NonBlankText String title,
        @NotNull @EvidenceText String text,
        @JsonProperty(required = true) @NonBlankText String contribution,
        @JsonProperty(required = true) @NonBlankText String sourceRef,
        @JsonProperty(required = true) @ReferenceUrl String referenceUrl,
        @JsonProperty(required = true) @ObservedDate String observedAt) {
}
