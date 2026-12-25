package com.eterate.common.dto.request;

import com.eterate.common.validation.EmailAddress;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.CodePointLength;

public record RegisterAccountRequest(
        @NotNull @NonBlankText String displayName,
        @EmailAddress String email,
        @NotNull @CodePointLength(min = 15, message = "must be at least {min} characters") String password) {
}
