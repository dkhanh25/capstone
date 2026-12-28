package com.eterate.job;

import java.time.Duration;

import com.eterate.integration.LanguageModel;

public interface ModelStep<T, D> {

    D run(LanguageModel model, T task, Duration timeout);
}
