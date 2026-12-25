package com.eterate.common.dto.response;

import java.util.List;

import com.eterate.common.dto.CriterionExample;
import com.eterate.common.dto.SupportAnchors;
import com.eterate.common.enums.TaskDepth;

public record CriterionContentResponse(String title, String domain, TaskDepth taskDepth, String goalContext,
        List<CriterionConditionResponse> conditions, List<String> optionalEnrichments, String acceptedEvidence,
        String inferenceLimits, SupportAnchors supportAnchors, List<CriterionExample> examples,
        List<String> prerequisites, List<CriterionSourceResponse> sources, String adaptationRationale) {
}
