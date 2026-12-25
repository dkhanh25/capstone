package com.eterate.job;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.AssessmentTask;
import com.eterate.common.dto.CitableSegment;
import com.eterate.common.dto.CitationDraft;
import com.eterate.common.dto.ConditionAnswer;
import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.ConditionDraft;
import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.SourceKind;
import com.eterate.exception.InvalidAssessmentException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AnswerChecker {

    private static final int MAX_CITATIONS = 4;
    private static final Pattern LINK = Pattern.compile("https?://|\\bwww\\.", Pattern.CASE_INSENSITIVE);

    private final Validator validator;

    public CriterionDraft toDraft(AssessmentTask task, AssessmentAnswer answer) {
        require(answer != null && answer.conditions() != null, "answer has no conditions");
        List<ConditionDraft> conditions = answer.conditions().stream()
                .map(condition -> toDraft(task, condition)).toList();
        requireEveryCondition(task, conditions);
        CriterionDraft draft = new CriterionDraft(task.criterionVersionId(), answer.explanation(),
                answer.limitation(), answer.unresolvedQuestion(), conditions);
        require(validator.validate(draft).isEmpty(), "malformed text");
        require(texts(draft).noneMatch(text -> LINK.matcher(text).find()), "text contains a link");
        return draft;
    }

    private ConditionDraft toDraft(AssessmentTask task, ConditionAnswer condition) {
        require(condition != null && condition.finding() != null && condition.segmentRefs() != null,
                "incomplete condition");
        List<CitableSegment> cited = condition.segmentRefs().stream().map(ref -> findSegment(task, ref)).toList();
        require(cited.size() >= condition.finding().getMinCitations() && cited.size() <= MAX_CITATIONS,
                "wrong number of citations");
        require(condition.finding() != Finding.SUPPORTED || hasOwnMaterial(cited), "only an opinion is cited");
        return new ConditionDraft(condition.ref(), condition.finding(), condition.reason(), cited.stream()
                .map(segment -> new CitationDraft(segment.evidenceRevisionId(), segment.start(), segment.end()))
                .toList());
    }

    private CitableSegment findSegment(AssessmentTask task, String ref) {
        CitableSegment segment = ref == null ? null : task.segments().get(ref);
        require(segment != null, "unknown segment");
        return segment;
    }

    private boolean hasOwnMaterial(List<CitableSegment> cited) {
        return cited.stream().anyMatch(segment -> segment.sourceKind() != SourceKind.REPORTED_OPINION);
    }

    private void requireEveryCondition(AssessmentTask task, List<ConditionDraft> conditions) {
        List<String> expected = task.prompt().criterion().conditions().stream().map(ConditionBrief::ref).toList();
        List<String> actual = conditions.stream().map(ConditionDraft::ref).toList();
        require(actual.size() == expected.size() && new HashSet<>(actual).equals(new HashSet<>(expected)),
                "conditions differ from the criterion");
    }

    private Stream<String> texts(CriterionDraft draft) {
        return Stream.concat(Stream.of(draft.explanation(), draft.limitation(), draft.unresolvedQuestion()),
                draft.conditions().stream().map(ConditionDraft::reason)).filter(Objects::nonNull);
    }

    private void require(boolean valid, String message) {
        if (!valid) {
            throw new InvalidAssessmentException(message);
        }
    }
}
