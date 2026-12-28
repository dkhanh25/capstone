package com.eterate.support;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.ConditionAnswer;
import com.eterate.common.dto.ConditionPassages;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.dto.MappingAnswer;
import com.eterate.common.dto.ModelPrompt;
import com.eterate.common.dto.PassageAnswer;
import com.eterate.common.dto.PlanPrompt;
import com.eterate.common.dto.StepAnswer;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.PassageLink;
import com.eterate.common.enums.SuggestionKind;
import com.eterate.common.enums.TaskKind;
import com.eterate.integration.LanguageModel;
import com.eterate.integration.ModelProtocol;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component
public class ScriptedModel implements LanguageModel {

    private final List<CriterionPrompt> prompts = new CopyOnWriteArrayList<>();
    private volatile Function<CriterionPrompt, AssessmentAnswer> script = prompt -> partial("S1", "S2");
    private volatile Function<CriterionPrompt, MappingAnswer> mapping = prompt -> noMatch("Chưa có đoạn nào.");
    private final List<PlanPrompt> planPrompts = new CopyOnWriteArrayList<>();
    private volatile Function<PlanPrompt, StepAnswer> planning = prompt -> suggestion("Đọc lại ca gửi 0.");

    @Override
    public String origin() {
        return "fixture-adapter";
    }

    @Override
    @SuppressWarnings("unchecked")
    public <P extends ModelPrompt, A> A ask(ModelProtocol<P, A> protocol, P prompt, Duration timeout) {
        return (A) switch (prompt) {
            case CriterionPrompt criterion -> {
                prompts.add(criterion);
                yield (protocol.taskKind() == TaskKind.MAPPING ? mapping : script).apply(criterion);
            }
            case PlanPrompt plan -> {
                planPrompts.add(plan);
                yield planning.apply(plan);
            }
        };
    }

    public void answer(Function<CriterionPrompt, AssessmentAnswer> script) {
        this.prompts.clear();
        this.script = script;
    }

    public void map(Function<CriterionPrompt, MappingAnswer> mapping) {
        this.prompts.clear();
        this.mapping = mapping;
    }

    public void suggest(Function<PlanPrompt, StepAnswer> planning) {
        this.planPrompts.clear();
        this.planning = planning;
    }

    public List<PlanPrompt> planPrompts() {
        return planPrompts;
    }

    public List<CriterionPrompt> prompts() {
        return prompts;
    }

    public static AssessmentAnswer partial(String firstRef, String secondRef) {
        return answerOf(new ConditionAnswer("R1", Finding.SUPPORTED, List.of(firstRef), "Có đầu vào."),
                new ConditionAnswer("R2", Finding.SUPPORTED, List.of(secondRef), "Có assertion."), missing("R3"));
    }

    public static MappingAnswer noMatch(String reason) {
        return new MappingAnswer(List.of(passages("R1"), passages("R2"), passages("R3")), reason);
    }

    public static ConditionPassages passages(String ref, PassageAnswer... passages) {
        return new ConditionPassages(ref, List.of(passages));
    }

    public static PassageAnswer direct(String first, String last) {
        return new PassageAnswer(first, last, PassageLink.DIRECT, "Nêu đầu vào của ca thử.");
    }

    public static StepAnswer suggestion(String task, String... sourceRefs) {
        return new StepAnswer(SuggestionKind.CLARIFY, task, "Hai câu bổ sung.", "Mỗi đầu vào có một câu.", 10,
                "Phần giải thích chưa nói tới giới hạn.", List.of(sourceRefs));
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
