package com.eterate.common.dto.request;

import com.eterate.common.constants.CatalogFormats;
import com.eterate.common.dto.CriterionContent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateCriterionRequest(
        @NotNull @Pattern(regexp = CatalogFormats.CODE) String code,
        @NotNull @Pattern(regexp = CatalogFormats.VERSION_LABEL) String versionLabel,
        @NotNull @Valid CriterionContent content) {
}
