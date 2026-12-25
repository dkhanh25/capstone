package com.eterate.config;

import java.math.BigDecimal;

import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("eterate.inference.budget")
public record BudgetProperties(@PositiveOrZero BigDecimal perRun, @PositiveOrZero BigDecimal perPeriod) {

    public boolean isConfigured() {
        return perRun != null && perPeriod != null;
    }
}
