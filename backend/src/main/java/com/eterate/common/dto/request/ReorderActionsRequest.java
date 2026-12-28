package com.eterate.common.dto.request;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record ReorderActionsRequest(
        @NotNull UUID expectedPlanRevisionId,
        @NotEmpty List<@NotNull UUID> actionIds) {
}
