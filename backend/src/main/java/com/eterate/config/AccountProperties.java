package com.eterate.config;

import java.net.URI;
import java.time.Duration;

import com.eterate.common.enums.RateLimit;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("eterate.account")
public record AccountProperties(
        @NotNull URI webUrl,
        @NotNull Duration linkLifetime,
        @NotNull Duration idleTimeout,
        @NotNull Duration absoluteTimeout,
        @NotNull Duration limitWindow,
        @Min(1) int registrationsPerWindow,
        @Min(1) int resendsPerWindow,
        @Min(1) int recoveriesPerWindow,
        @Min(1) int loginsPerWindow) {

    public int maxPerWindow(RateLimit limit) {
        return switch (limit) {
            case REGISTRATION -> registrationsPerWindow;
            case VERIFICATION_RESEND -> resendsPerWindow;
            case RECOVERY -> recoveriesPerWindow;
            case LOGIN -> loginsPerWindow;
        };
    }
}
