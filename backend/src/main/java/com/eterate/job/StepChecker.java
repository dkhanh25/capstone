package com.eterate.job;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

import com.eterate.common.dto.FocusBrief;
import com.eterate.common.dto.PlanTask;
import com.eterate.common.dto.StepAnswer;
import com.eterate.common.dto.SuggestedStep;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.SuggestionKind;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.util.Links;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StepChecker {

    private static final int MAX_SOURCES = 2;

    private final Validator validator;

    public SuggestedStep toStep(PlanTask task, StepAnswer answer) {
        int minutes = answer.estimatedMinutes();
        require(minutes > 0 && minutes <= task.prompt().minutes(), "step does not fit the time");
        require(answer.kind() == SuggestionKind.CLARIFY || !isConflict(task.prompt().focus()),
                "conflicting evidence needs clarification");
        SuggestedStep step = new SuggestedStep(answer.kind(), answer.task(), answer.expectedOutput(),
                answer.completionCondition(), minutes, answer.reason(), findSources(task, answer.sourceRefs()));
        require(validator.validate(step).isEmpty(), "malformed text");
        require(Stream.of(step.task(), step.expectedOutput(), step.completionCondition(), step.reason())
                .noneMatch(Links::appearIn), "text contains a link");
        return step;
    }

    private boolean isConflict(FocusBrief focus) {
        return focus != null && focus.gap() == Finding.CONFLICTING;
    }

    private List<Integer> findSources(PlanTask task, List<String> refs) {
        require(refs.size() <= MAX_SOURCES && new HashSet<>(refs).size() == refs.size()
                && task.sourcePositions().keySet().containsAll(refs), "unknown or repeated source");
        return refs.stream().map(task.sourcePositions()::get).toList();
    }

    private void require(boolean valid, String message) {
        if (!valid) {
            throw new InvalidAnswerException(message);
        }
    }
}
