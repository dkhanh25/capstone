package com.eterate.common.dto.request;

import com.eterate.common.enums.ReminderState;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record SaveReminderRequest(
        @JsonProperty(required = true) String localDueAt,
        @JsonProperty(required = true) String timezone,
        @NotNull Boolean emailOptIn,
        @NotNull ReminderState state) {
}
