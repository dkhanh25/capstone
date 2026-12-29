package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.CriterionScope;

public record PersonalCriterionVersionResponse(UUID id, UUID versionId, int versionNo, CriterionScope scope,
        String title, List<PersonalConditionResponse> conditions, List<String> sources, Instant createdAt) {
}
