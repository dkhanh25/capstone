package com.eterate.common.dto.request;

import com.eterate.common.validation.EmailAddress;
import jakarta.validation.constraints.NotEmpty;

public record CreateSessionRequest(
        @EmailAddress String email,
        @NotEmpty String password) {
}
