package com.eterate.common.dto.response;

import java.util.UUID;

public record GapCitationResponse(UUID evidenceRevisionId, int start, int end, String excerpt) {
}
