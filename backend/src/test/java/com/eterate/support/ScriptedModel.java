package com.eterate.support;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.AssessmentPrompt;
import com.eterate.common.dto.ConditionAnswer;
import com.eterate.common.enums.Finding;
import com.eterate.integration.AssessmentModel;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component
public class ScriptedModel implements AssessmentModel {

    private final List<AssessmentPrompt> prompts = new CopyOnWriteArrayList<>();
    private volatile Function<AssessmentPrompt, AssessmentAnswer> script = prompt -> partial("S1", "S2");

    @Override
    public String origin() {
        return "fixture-adapter";
    }

    @Override
    public AssessmentAnswer assess(AssessmentPrompt prompt, Duration timeout) {
        prompts.add(prompt);
        return script.apply(prompt);
    }

    public void answer(Function<AssessmentPrompt, AssessmentAnswer> script) {
        this.prompts.clear();
        this.script = script;
    }

    public List<AssessmentPrompt> prompts() {
        return prompts;
    }

    public static AssessmentAnswer partial(String firstRef, String secondRef) {
        return answerOf(new ConditionAnswer("R1", Finding.SUPPORTED, List.of(firstRef), "Có đầu vào."),
                new ConditionAnswer("R2", Finding.SUPPORTED, List.of(secondRef), "Có assertion."), missing("R3"));
    }

    public static AssessmentAnswer insufficient() {
        return answerOf(missing("R1"), missing("R2"), missing("R3"));
    }

    public static ConditionAnswer missing(String ref) {
        return new ConditionAnswer(ref, Finding.MISSING, List.of(), "Chưa nêu.");
    }

    public static AssessmentAnswer answerOf(ConditionAnswer... conditions) {
        return new AssessmentAnswer(List.of(conditions), "Đã giải thích biên dưới.", "Chỉ xem lời giải thích.",
                "Ca nào chưa kiểm tra?");
    }
}
