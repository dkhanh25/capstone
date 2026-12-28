package com.eterate.integration;

import java.time.Duration;

import com.eterate.common.dto.CriterionPrompt;

public interface LanguageModel {

    String origin();

    <A> A ask(ModelProtocol<A> protocol, CriterionPrompt prompt, Duration timeout);
}
