package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.CriterionStatus;

public record CatalogVersionResponse(UUID criterionId, UUID criterionVersionId, String code, String versionLabel,
        CriterionStatus status, CriterionContentResponse content, CatalogReviewResponse validReview,
        Instant publishedAt, Instant retiredAt) {
}
