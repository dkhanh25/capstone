package com.eterate.common.dto.request;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SavePriorityOrderRequest(
        @JsonProperty(required = true) UUID expectedPriorityId,
        @NotNull @Size(min = 1, max = 100) List<@NotNull @Valid PriorityDraft> items) {
}
