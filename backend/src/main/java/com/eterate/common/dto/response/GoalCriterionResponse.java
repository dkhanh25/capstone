package com.eterate.common.dto.response;

import java.util.UUID;

import com.eterate.common.enums.CriterionRole;
import com.eterate.common.enums.CriterionScope;

public record GoalCriterionResponse(UUID criterionVersionId, UUID criterionId, CriterionScope scope,
        CriterionRole role, String title, String versionLabel, boolean selectable) {
}
