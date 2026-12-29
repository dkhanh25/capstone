package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.Comparison;
import com.eterate.common.enums.HistoryKind;

public record HistoryEventResponse(HistoryKind kind, UUID eventId, Instant occurredAt, UUID resourceId,
        UUID planRevisionId, UUID reviewId, String summary, Comparison comparison) {
}
