package com.eterate.common.dto;

import java.time.Instant;
import java.util.UUID;

public record HistoryPosition(UUID goalId, Instant occurredAt, UUID eventId) {

    public static HistoryPosition start(UUID goalId) {
        return new HistoryPosition(goalId, UpdatedAtPosition.START.updatedAt(), UpdatedAtPosition.START.id());
    }
}
