package com.eterate.job;

import java.time.Duration;

import com.eterate.common.dto.CriterionTask;
import com.eterate.integration.LanguageModel;

public interface CriterionStep<D> {

    D run(LanguageModel model, CriterionTask task, Duration timeout);
}
