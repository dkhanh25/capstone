package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.enums.FocusType;
import jakarta.validation.constraints.NotNull;

public record PlanFocus(@NotNull FocusType type, @NotNull UUID id) {
}
