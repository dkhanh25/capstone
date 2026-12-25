package com.eterate.security;

import java.text.Normalizer;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm;
import org.springframework.stereotype.Component;

@Component
public class PasswordHasher {

    private static final String CURRENT = "pbkdf2-sha256-600k";
    private static final int SALT_BYTES = 16;
    private static final int ITERATIONS = 600_000;

    private final PasswordEncoder encoder = new DelegatingPasswordEncoder(CURRENT, Map.of(CURRENT,
            new Pbkdf2PasswordEncoder("", SALT_BYTES, ITERATIONS, SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256)));
    private final String unknownAccountHash = hash(UUID.randomUUID().toString());

    public String hash(String password) {
        return encoder.encode(normalize(password));
    }

    public boolean matches(String password, String hash) {
        boolean matched = encoder.matches(normalize(password), hash == null ? unknownAccountHash : hash);
        return matched && hash != null;
    }

    private static String normalize(String password) {
        return Normalizer.normalize(password, Normalizer.Form.NFC);
    }
}
