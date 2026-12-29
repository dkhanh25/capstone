package com.eterate.config;

import java.time.Duration;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("eterate.reminder")
public record ReminderProperties(
        @NotNull Duration deliveryWindow,
        @NotNull Duration lease,
        @Min(1) int maxAttempts,
        @NotNull Duration retryDelay,
        @NotNull Duration recoveryInterval) {
}
