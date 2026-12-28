package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.ReviewOutcome;

public record CatalogReviewResponse(UUID id, UUID criterionVersionId, ReviewOutcome outcome, String reviewerName,
        String reviewerRole, String note, Instant reviewedAt) {
}
