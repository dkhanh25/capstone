package com.eterate.common.dto;

import java.util.List;

public record CriterionBrief(String title, List<ConditionBrief> conditions, String acceptedEvidence,
        List<String> optionalEnrichments, String inferenceLimits, List<CriterionExample> examples) {
}
