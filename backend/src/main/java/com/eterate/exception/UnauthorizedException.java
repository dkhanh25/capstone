package com.eterate.exception;

import com.eterate.common.enums.ErrorCode;

public class UnauthorizedException extends ApiException {

    public UnauthorizedException(ErrorCode errorCode) {
        super(errorCode);
    }
}
