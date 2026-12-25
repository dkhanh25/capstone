package com.eterate.common.dto.request;

import com.eterate.common.validation.EmailAddress;

public record RequestVerificationRequest(
        @EmailAddress String email) {
}
