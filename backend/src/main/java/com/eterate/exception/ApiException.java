package com.eterate.exception;

import com.eterate.common.enums.ErrorCode;
import lombok.Getter;

@Getter
public abstract class ApiException extends RuntimeException {

    private final ErrorCode errorCode;

    protected ApiException(ErrorCode errorCode) {
        super(errorCode.code());
        this.errorCode = errorCode;
    }
}
