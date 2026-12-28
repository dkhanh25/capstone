package com.eterate.job;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

import com.eterate.common.dto.CitableSegment;
import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.ConditionPassages;
import com.eterate.common.dto.CriterionMapping;
import com.eterate.common.dto.CriterionTask;
import com.eterate.common.dto.MappingAnswer;
import com.eterate.common.dto.PassageAnswer;
import com.eterate.common.dto.ProposalDraft;
import com.eterate.common.enums.PassageLink;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.util.Links;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MappingChecker {

    private static final int MAX_PASSAGES = 4;

    private final Validator validator;

    public CriterionMapping toMapping(CriterionTask task, MappingAnswer answer) {
        requireEveryCondition(task, answer.conditions());
        List<ProposalDraft> proposals = answer.conditions().stream()
                .flatMap(condition -> toProposals(task, condition)).toList();
        require(new HashSet<>(proposals.stream().map(this::place).toList()).size() == proposals.size(),
                "repeated passage");
        require(proposals.isEmpty() == (answer.noMatchReason() != null), "reason for no match does not fit");
        CriterionMapping mapping = new CriterionMapping(proposals, answer.noMatchReason());
        require(validator.validate(mapping).isEmpty(), "malformed text");
        require(Stream.concat(proposals.stream().map(ProposalDraft::reason), Stream.ofNullable(answer.noMatchReason()))
                .noneMatch(Links::appearIn), "text contains a link");
        return mapping;
    }

    private Stream<ProposalDraft> toProposals(CriterionTask task, ConditionPassages condition) {
        List<PassageAnswer> direct = condition.passages().stream()
                .filter(passage -> passage.link() == PassageLink.DIRECT).toList();
        require(direct.size() <= MAX_PASSAGES, "too many passages");
        return direct.stream().map(passage -> toProposal(task, condition.ref(), passage));
    }

    private ProposalDraft toProposal(CriterionTask task, String conditionRef, PassageAnswer passage) {
        CitableSegment first = findSegment(task, passage.first());
        CitableSegment last = findSegment(task, passage.last());
        require(first.evidenceRevisionId().equals(last.evidenceRevisionId()) && first.start() <= last.start(),
                "passage is not one range");
        return new ProposalDraft(task.criterionVersionId(), conditionRef, first.evidenceRevisionId(), first.start(),
                last.end(), passage.reason());
    }

    private CitableSegment findSegment(CriterionTask task, String ref) {
        CitableSegment segment = task.segments().get(ref);
        require(segment != null, "unknown segment");
        return segment;
    }

    private List<Object> place(ProposalDraft proposal) {
        return List.of(proposal.conditionRef(), proposal.evidenceRevisionId(), proposal.start(), proposal.end());
    }

    private void requireEveryCondition(CriterionTask task, List<ConditionPassages> conditions) {
        List<String> expected = task.prompt().criterion().conditions().stream().map(ConditionBrief::ref).toList();
        List<String> actual = conditions.stream().map(ConditionPassages::ref).toList();
        require(actual.size() == expected.size() && new HashSet<>(actual).equals(new HashSet<>(expected)),
                "conditions differ from the criterion");
    }

    private void require(boolean valid, String message) {
        if (!valid) {
            throw new InvalidAnswerException(message);
        }
    }
}
