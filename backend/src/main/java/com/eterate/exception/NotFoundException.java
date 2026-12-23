package com.eterate.exception;

import com.eterate.common.enums.ErrorCode;

public class NotFoundException extends ApiException {

    public NotFoundException() {
        super(ErrorCode.RESOURCE_NOT_FOUND);
    }
}
