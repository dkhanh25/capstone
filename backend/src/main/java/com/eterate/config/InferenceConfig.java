package com.eterate.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({ InferenceProperties.class, BudgetProperties.class })
public class InferenceConfig {
}
