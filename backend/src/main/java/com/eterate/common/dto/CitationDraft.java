package com.eterate.common.dto;

import java.util.UUID;

public record CitationDraft(UUID evidenceRevisionId, int start, int end) {
}
