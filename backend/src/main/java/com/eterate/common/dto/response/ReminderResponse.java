package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.ReminderState;

public record ReminderResponse(
        UUID id,
        UUID goalId,
        int scheduleVersion,
        String localDueAt,
        String timezone,
        boolean emailOptIn,
        ReminderState state,
        Instant dueAt) {
}
