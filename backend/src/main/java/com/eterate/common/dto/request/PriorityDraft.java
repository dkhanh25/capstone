package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;

public record PriorityDraft(@NotNull UUID gapId, @NotNull @NonBlankText String reason) {
}
