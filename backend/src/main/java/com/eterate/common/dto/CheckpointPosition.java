package com.eterate.common.dto;

import java.time.Instant;
import java.util.UUID;

public record CheckpointPosition(Instant dueAt, UUID reminderId) {

    public static final CheckpointPosition START = new CheckpointPosition(
            Instant.parse("0001-01-01T00:00:00Z"), new UUID(0L, 0L));
}
