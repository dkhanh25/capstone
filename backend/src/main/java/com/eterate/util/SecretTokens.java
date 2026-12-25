package com.eterate.util;

import java.security.SecureRandom;
import java.util.Base64;

public final class SecretTokens {

    public static final String PATTERN = "[A-Za-z0-9_-]{43}";

    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    private SecretTokens() {
    }

    public static String generate() {
        byte[] bytes = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
