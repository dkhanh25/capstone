package com.eterate.common.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record SplitActionRequest(@NotNull @Valid StepDraft first, @NotNull @Valid StepDraft second) {
}
