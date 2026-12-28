package com.eterate.integration;

import java.time.Duration;

import com.eterate.common.dto.ModelPrompt;

public interface LanguageModel {

    String origin();

    <P extends ModelPrompt, A> A ask(ModelProtocol<P, A> protocol, P prompt, Duration timeout);
}
