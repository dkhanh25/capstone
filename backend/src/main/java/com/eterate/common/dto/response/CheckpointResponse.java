package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.CheckpointState;

public record CheckpointResponse(
        UUID reminderId,
        UUID goalId,
        int scheduleVersion,
        Instant dueAt,
        String timezone,
        CheckpointState state) {
}
