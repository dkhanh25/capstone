package com.eterate.common.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.eterate.common.enums.PersonalCriterionState;

public record PersonalCriterionResponse(UUID id, PersonalCriterionState state,
        PersonalCriterionVersionResponse latestVersion, Instant archivedAt) {
}
