package com.eterate.common.dto;

import java.util.List;

public record PlanCriterionBrief(String title, List<ConditionBrief> conditions, String acceptedEvidence,
        String inferenceLimits, List<SourceBrief> sources) {
}
