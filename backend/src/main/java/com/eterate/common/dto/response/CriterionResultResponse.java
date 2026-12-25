package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.Currentness;
import com.eterate.common.enums.Support;

public record CriterionResultResponse(UUID criterionVersionId, Support support, Currentness currentness,
        String explanation, String limitation, String unresolvedQuestion, List<ConditionResultResponse> conditions) {
}
