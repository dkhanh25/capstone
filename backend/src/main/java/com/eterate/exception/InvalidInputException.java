package com.eterate.exception;

import com.eterate.common.enums.ErrorCode;

public class InvalidInputException extends ApiException {

    public InvalidInputException(ErrorCode errorCode) {
        super(errorCode);
    }
}
