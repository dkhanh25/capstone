package com.eterate.config;

import java.net.URI;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ModelEndpoint(
        @NotNull URI url,
        @NotBlank String name,
        String apiKey,
        @NotBlank String effort,
        @Min(1) int maxConcurrent) {

    public boolean hasKey() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    public String toString() {
        return "ModelEndpoint[name=" + name + "]";
    }
}
