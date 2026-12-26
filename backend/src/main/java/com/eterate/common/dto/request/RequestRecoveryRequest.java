package com.eterate.common.dto.request;

import com.eterate.common.validation.EmailAddress;

public record RequestRecoveryRequest(
        @EmailAddress String email) {
}
