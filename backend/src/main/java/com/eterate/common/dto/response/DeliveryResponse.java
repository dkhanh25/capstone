package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.DeliveryChannel;
import com.eterate.common.enums.DeliveryState;

public record DeliveryResponse(
        UUID id,
        int scheduleVersion,
        Instant dueAt,
        DeliveryChannel channel,
        DeliveryState state,
        Instant updatedAt) {
}
