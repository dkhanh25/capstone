package com.eterate.common.dto;

import java.util.List;

public record CriterionBrief(String title, String goalContext, List<ConditionBrief> conditions,
        String acceptedEvidence, List<String> optionalEnrichments, String inferenceLimits,
        List<CriterionExample> examples) {
}
