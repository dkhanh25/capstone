package com.eterate.common.dto.request;

import com.eterate.common.constants.CatalogFormats;
import com.eterate.common.dto.CriterionContent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateCriterionVersionRequest(
        @NotNull @Pattern(regexp = CatalogFormats.VERSION_LABEL) String versionLabel,
        @NotNull @Valid CriterionContent content) {
}
