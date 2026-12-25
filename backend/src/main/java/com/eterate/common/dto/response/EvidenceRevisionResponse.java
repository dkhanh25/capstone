package com.eterate.common.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EvidenceRevisionResponse(UUID revisionId, int revisionNo, String title, String text,
        String contribution, String sourceRef, String referenceUrl, LocalDate observedAt, Instant createdAt) {
}
