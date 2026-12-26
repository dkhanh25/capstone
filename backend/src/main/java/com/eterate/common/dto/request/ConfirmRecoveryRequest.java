package com.eterate.common.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.CodePointLength;

public record ConfirmRecoveryRequest(
        @NotEmpty String token,
        @NotNull @CodePointLength(min = 15, message = "must be at least {min} characters") String newPassword) {
}
