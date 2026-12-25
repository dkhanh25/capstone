package com.eterate.common.dto.request;

import jakarta.validation.constraints.NotEmpty;

public record ConfirmVerificationRequest(
        @NotEmpty String token,
        @NotEmpty String password) {
}
