package com.eterate.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

public record StepResponse(String task, String expectedOutput, String completionCondition,
        @JsonInclude(JsonInclude.Include.NON_NULL) Integer estimatedMinutes) {
}
