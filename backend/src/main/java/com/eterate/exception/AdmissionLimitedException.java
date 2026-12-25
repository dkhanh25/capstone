package com.eterate.exception;

import java.time.Duration;

import com.eterate.common.enums.ErrorCode;
import lombok.Getter;

@Getter
public class AdmissionLimitedException extends ApiException {

    private final Duration retryAfter;

    public AdmissionLimitedException(Duration retryAfter) {
        super(ErrorCode.ADMISSION_LIMITED);
        this.retryAfter = retryAfter;
    }
}
