package com.eterate.common.dto;

import com.eterate.common.constants.CatalogFormats;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ConditionContent(
        @NotNull @Pattern(regexp = CatalogFormats.CONDITION_REF) String ref,
        @NotNull @NonBlankText String title,
        @NotNull @NonBlankText String text) {
}
