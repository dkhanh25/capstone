package com.eterate.config;

import java.time.Duration;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("eterate.inference")
public record InferenceProperties(
        @NotBlank String methodVersion,
        @NotNull Duration deadline,
        @Min(1) int maxPendingRuns,
        @Min(1) int maxEvidence,
        @Min(1) int maxEvidenceCharacters,
        @Min(1) int maxCriteria) {
}
