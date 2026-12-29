package com.eterate.common.dto;

import java.time.Instant;
import java.util.UUID;

public record DeliveryPosition(Instant dueAt, UUID id) {

    public static final DeliveryPosition START = new DeliveryPosition(
            Instant.parse("9999-12-31T23:59:59Z"), new UUID(-1L, -1L));
}
