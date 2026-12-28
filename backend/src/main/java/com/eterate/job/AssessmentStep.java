package com.eterate.job;

import java.time.Duration;

import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.dto.CriterionTask;
import com.eterate.integration.AssessmentProtocol;
import com.eterate.integration.LanguageModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AssessmentStep implements ModelStep<CriterionTask, CriterionDraft> {

    private final AssessmentProtocol protocol;
    private final AnswerChecker checker;

    @Override
    public CriterionDraft run(LanguageModel model, CriterionTask task, Duration timeout) {
        return checker.toDraft(task, model.ask(protocol, task.prompt(), timeout));
    }
}
