package com.eterate.common.dto;

import java.util.List;

public record AssessmentAnswer(List<ConditionAnswer> conditions, String explanation, String limitation,
        String unresolvedQuestion) {
}
