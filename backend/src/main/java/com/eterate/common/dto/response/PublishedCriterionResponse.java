package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

public record PublishedCriterionResponse(UUID criterionId, UUID criterionVersionId, String code, String versionLabel,
        CriterionContentResponse content, Instant publishedAt) {
}
