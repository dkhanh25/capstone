package com.eterate.common.dto;

import com.eterate.common.enums.ActionState;

public record StepBrief(String task, String expectedOutput, String completionCondition, Integer estimatedMinutes,
        ActionState state, String obstacle) {
}
