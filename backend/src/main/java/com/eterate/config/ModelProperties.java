package com.eterate.config;

import java.time.Duration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("eterate.inference.model")
public record ModelProperties(
        boolean live,
        @NotNull @Valid ModelEndpoint primary,
        @NotNull @Valid ModelEndpoint backup,
        @NotNull Duration backupAfter) {

    @AssertTrue(message = "a live model needs the key of the primary model")
    public boolean isPrimaryKeyPresentWhenLive() {
        return !live || primary.hasKey();
    }
}
