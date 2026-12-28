package com.eterate.job;

import java.time.Duration;

import com.eterate.common.dto.CriterionMapping;
import com.eterate.common.dto.CriterionTask;
import com.eterate.integration.LanguageModel;
import com.eterate.integration.MappingProtocol;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MappingStep implements ModelStep<CriterionTask, CriterionMapping> {

    private final MappingProtocol protocol;
    private final MappingChecker checker;

    @Override
    public CriterionMapping run(LanguageModel model, CriterionTask task, Duration timeout) {
        return checker.toMapping(task, model.ask(protocol, task.prompt(), timeout));
    }
}
