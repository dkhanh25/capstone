package com.eterate.common.dto;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.SourceKind;

public record EvidenceRow(UUID id, SourceKind sourceKind, long version, UUID revisionId, int revisionNo,
        String title, Instant updatedAt, boolean inUse) {
}
