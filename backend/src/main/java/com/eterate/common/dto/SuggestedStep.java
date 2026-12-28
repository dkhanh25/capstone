package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.enums.SuggestionKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SuggestedStep(
        SuggestionKind kind,
        @NotBlank @Size(max = MAX_CHARACTERS) String task,
        @NotBlank @Size(max = MAX_CHARACTERS) String expectedOutput,
        @NotBlank @Size(max = MAX_CHARACTERS) String completionCondition,
        int estimatedMinutes,
        @NotBlank @Size(max = MAX_CHARACTERS) String reason,
        List<Integer> sourcePositions) {

    private static final int MAX_CHARACTERS = 800;
}
