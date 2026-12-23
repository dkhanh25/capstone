package com.eterate.exception;

import com.eterate.common.enums.ErrorCode;

public class BadRequestException extends ApiException {

    public BadRequestException() {
        super(ErrorCode.INVALID_REQUEST);
    }
}
