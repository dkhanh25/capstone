package com.eterate.exception;

import java.time.Duration;

import com.eterate.common.enums.ErrorCode;
import lombok.Getter;

@Getter
public class TooManyRequestsException extends ApiException {

    private final Duration retryAfter;

    public TooManyRequestsException(ErrorCode errorCode, Duration retryAfter) {
        super(errorCode);
        this.retryAfter = retryAfter;
    }
}
