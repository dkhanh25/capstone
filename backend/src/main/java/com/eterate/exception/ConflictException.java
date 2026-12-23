package com.eterate.exception;

import com.eterate.common.enums.ErrorCode;

public class ConflictException extends ApiException {

    public ConflictException(ErrorCode errorCode) {
        super(errorCode);
    }
}
