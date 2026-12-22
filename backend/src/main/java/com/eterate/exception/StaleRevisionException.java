package com.eterate.exception;

import com.eterate.common.enums.ErrorCode;

public class StaleRevisionException extends ApiException {

    public StaleRevisionException() {
        super(ErrorCode.STALE_REVISION);
    }
}
