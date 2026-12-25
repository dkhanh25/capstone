package com.eterate.exception;

import com.eterate.common.enums.RunReason;
import lombok.Getter;

@Getter
public class ModelException extends RuntimeException {

    private final RunReason reason;
    private final boolean retryable;

    public ModelException(RunReason reason, boolean retryable) {
        super(reason.getValue());
        this.reason = reason;
        this.retryable = retryable;
    }
}
