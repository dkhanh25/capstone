package com.eterate.common.dto.request;

import com.eterate.common.dto.Change;
import com.eterate.common.validation.NonBlankText;
import com.eterate.util.Texts;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StepDraft(
        @NotNull @NonBlankText String task,
        @NotNull @NonBlankText String expectedOutput,
        @NotNull @NonBlankText String completionCondition,
        Change<@NotNull @Min(1) Integer> estimatedMinutes) {

    public StepDraft stripped() {
        return new StepDraft(Texts.strip(task), Texts.strip(expectedOutput), Texts.strip(completionCondition),
                estimatedMinutes);
    }
}
