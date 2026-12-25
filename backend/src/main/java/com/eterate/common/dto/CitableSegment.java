package com.eterate.common.dto;

import java.util.UUID;

import com.eterate.common.enums.SourceKind;

public record CitableSegment(UUID evidenceRevisionId, SourceKind sourceKind, int start, int end) {
}
