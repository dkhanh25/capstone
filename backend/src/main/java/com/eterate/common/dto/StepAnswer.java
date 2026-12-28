package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.enums.SuggestionKind;

public record StepAnswer(SuggestionKind kind, String task, String expectedOutput, String completionCondition,
        int estimatedMinutes, String reason, List<String> sourceRefs) {
}
