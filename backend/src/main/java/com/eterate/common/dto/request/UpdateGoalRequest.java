package com.eterate.common.dto.request;

import java.util.List;

import com.eterate.common.dto.Change;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateGoalRequest(
        Change<@NotNull @NonBlankText String> title,
        Change<@NonBlankText String> skillContext,
        Change<@Min(1) Integer> minutesPerSession,
        Change<@NotNull List<@NotNull @Valid CriterionSelection>> criteria) {

    public boolean changesNothing() {
        return !title.present() && !skillContext.present() && !minutesPerSession.present() && !criteria.present();
    }
}
