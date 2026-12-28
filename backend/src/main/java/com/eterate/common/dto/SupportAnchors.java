package com.eterate.common.dto;

import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;

public record SupportAnchors(
        @NotNull @NonBlankText String supported,
        @NotNull @NonBlankText String partial,
        @NotNull @NonBlankText String insufficient,
        @NotNull @NonBlankText String conflicting) {
}
