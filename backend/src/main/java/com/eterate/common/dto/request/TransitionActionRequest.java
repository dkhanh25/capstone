package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.dto.Change;
import com.eterate.common.enums.ActionEvent;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record TransitionActionRequest(
        @NotNull ActionEvent event,
        Change<@NotNull @NonBlankText String> reason,
        Change<@NotNull @Valid RecordResultRequest> result,
        Change<@NotNull UUID> resultId) {
}
