package com.eterate.common.dto.request;

import com.eterate.common.enums.GoalEvent;
import jakarta.validation.constraints.NotNull;

public record TransitionGoalRequest(@NotNull GoalEvent event) {
}
