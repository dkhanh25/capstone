package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.enums.DraftKind;
import com.eterate.common.validation.NonBlankText;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.CodePointLength;

public record SaveDraftRequest(
        @NotNull DraftKind kind,
        @JsonProperty(required = true) UUID actionId,
        @NotNull @NonBlankText @CodePointLength(max = 20_000) String text) {
}
