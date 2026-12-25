package com.eterate.common.dto.request;

import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;

public record UpdateAccountRequest(
        @NotNull @NonBlankText String displayName) {
}
