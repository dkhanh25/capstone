package com.eterate.job;

import java.time.Duration;

import com.eterate.common.dto.PlanTask;
import com.eterate.common.dto.SuggestedStep;
import com.eterate.integration.LanguageModel;
import com.eterate.integration.PlanProtocol;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PlanningStep implements ModelStep<PlanTask, SuggestedStep> {

    private final PlanProtocol protocol;
    private final StepChecker checker;

    @Override
    public SuggestedStep run(LanguageModel model, PlanTask task, Duration timeout) {
        return checker.toStep(task, model.ask(protocol, task.prompt(), timeout));
    }
}
