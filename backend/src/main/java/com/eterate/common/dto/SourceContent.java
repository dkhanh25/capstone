package com.eterate.common.dto;

import com.eterate.common.enums.SourceClaim;
import com.eterate.common.validation.NonBlankText;
import com.eterate.common.validation.ObservedDate;
import com.eterate.common.validation.ReferenceUrl;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record SourceContent(
        @NotNull @NonBlankText String title,
        @JsonProperty(required = true) @ReferenceUrl String url,
        @JsonProperty(required = true) @NonBlankText String version,
        @JsonProperty(required = true) @ObservedDate String accessedOn,
        @NotNull @NonBlankText String locator,
        @NotNull SourceClaim claim,
        @NotNull @NonBlankText String reuseStatus) {
}
