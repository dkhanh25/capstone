package com.eterate.common.dto;

import com.eterate.common.enums.ExampleKind;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;

public record CriterionExample(@NotNull ExampleKind kind, @NotNull @NonBlankText String text) {
}
