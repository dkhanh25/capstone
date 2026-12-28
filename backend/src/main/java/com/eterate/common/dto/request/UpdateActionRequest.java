package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.dto.Change;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateActionRequest(
        Change<@NotNull @NonBlankText String> task,
        Change<@NotNull @NonBlankText String> expectedOutput,
        Change<@NotNull @NonBlankText String> completionCondition,
        Change<@NotNull @Min(1) Integer> estimatedMinutes,
        Change<@NotNull UUID> suggestionVersionId) {

    public boolean changesNothing() {
        return !task.present() && !expectedOutput.present() && !completionCondition.present()
                && !estimatedMinutes.present();
    }
}
