package com.eterate.common.constants;

public final class ApiHeaders {

    public static final String CORRELATION_ID = "X-Correlation-ID";
    public static final String IDEMPOTENCY_KEY = "Idempotency-Key";
    public static final String IDEMPOTENCY_KEY_PATTERN = "^[A-Za-z0-9._:-]{1,128}$";
    public static final String ENTITY_TAG_PATTERN = "^\"[A-Za-z0-9._:-]+\"$";

    private ApiHeaders() {
    }
}
