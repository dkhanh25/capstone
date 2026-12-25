package com.eterate.common.dto;

import java.time.Instant;
import java.util.UUID;

public record UpdatedAtPosition(Instant updatedAt, UUID id) {

    public static final UpdatedAtPosition START = new UpdatedAtPosition(Instant.parse("9999-12-31T23:59:59Z"),
            new UUID(-1L, -1L));
}
