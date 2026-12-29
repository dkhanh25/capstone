package com.eterate.service.impl;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.eterate.common.dto.AssessmentDraft;
import com.eterate.common.dto.AssessmentPosition;
import com.eterate.common.dto.CitationDraft;
import com.eterate.common.dto.ConditionDraft;
import com.eterate.common.dto.CriterionDraft;
import com.eterate.common.dto.PinnedMapping;
import com.eterate.common.dto.response.AssessmentResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.entity.Assessment;
import com.eterate.common.entity.Citation;
import com.eterate.common.entity.ConditionResult;
import com.eterate.common.entity.CriterionCondition;
import com.eterate.common.entity.CriterionResult;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.entity.Evidence;
import com.eterate.common.entity.EvidenceRevision;
import com.eterate.common.entity.Goal;
import com.eterate.common.entity.GoalRevision;
import com.eterate.common.entity.InferenceRun;
import com.eterate.common.entity.RunCriterion;
import com.eterate.common.entity.RunEvidence;
import com.eterate.common.enums.Currentness;
import com.eterate.common.enums.MappingStatus;
import com.eterate.exception.BadRequestException;
import com.eterate.exception.InvalidAnswerException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.AssessmentMapper;
import com.eterate.repository.AssessmentRepository;
import com.eterate.repository.CriterionResultRepository;
import com.eterate.repository.CriterionVersionRepository;
import com.eterate.repository.EvidenceRepository;
import com.eterate.repository.EvidenceRevisionRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalRevisionRepository;
import com.eterate.service.AssessmentService;
import com.eterate.service.PinnedMappingService;
import com.eterate.util.CursorCodec;
import com.eterate.util.NormalizedText;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessments;
    private final CriterionResultRepository results;
    private final GoalRepository goals;
    private final GoalRevisionRepository goalRevisions;
    private final EvidenceRepository evidenceItems;
    private final EvidenceRevisionRepository evidenceRevisions;
    private final CriterionVersionRepository criterionVersions;
    private final PinnedMappingService pinnedMappings;
    private final AssessmentMapper mapper;
    private final CursorCodec cursors;
    private final Validator validator;

    @Override
    public PageResponse<AssessmentResponse> list(UUID ownerId, UUID goalId, String cursor, int limit) {
        AssessmentPosition after = cursor == null
                ? AssessmentPosition.start(goalId)
                : cursors.decode(cursor, AssessmentPosition.class);
        if (!goals.existsByIdAndOwnerId(goalId, ownerId)) {
            throw new NotFoundException();
        }
        if (!after.goalId().equals(goalId)) {
            throw new BadRequestException();
        }
        List<Assessment> rows = assessments.findPageAfter(ownerId, goalId, after.createdAt(), after.id(),
                Limit.of(limit + 1));
        return PageResponse.of(rows, limit, mapper::toResponse, this::cursorAt);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(InferenceRun run, AssessmentDraft draft) {
        require(validator.validate(draft).isEmpty(), "malformed draft");
        Goal goal = goals.findForUpdate(run.getGoalId(), run.getOwnerId()).orElseThrow(NotFoundException::new);
        Set<UUID> currentTargets = currentTargets(run, goal);
        List<CriterionResult> criteria = buildResults(run, draft, currentTargets);
        results.retire(goal.getId(), criteria.stream()
                .filter(result -> result.getCurrentness() == Currentness.CURRENT)
                .map(CriterionResult::getCriterionId).toList());
        assessments.save(new Assessment(run, draft.modelOrigin(), criteria));
    }

    private Set<UUID> currentTargets(InferenceRun run, Goal goal) {
        GoalRevision pinned = goalRevisions.findById(run.getGoalRevisionId()).orElseThrow();
        GoalRevision current = goal.getCurrentRevision();
        boolean inputsCurrent = current.hasSameSkillContext(pinned) && usesCurrentEvidence(run);
        if (!inputsCurrent) {
            return Set.of();
        }
        Set<UUID> targets = new HashSet<>(current.getTargetVersionIds());
        targets.removeAll(pinnedMappings.findCriteriaWithChanges(run));
        return targets;
    }

    private boolean usesCurrentEvidence(InferenceRun run) {
        Set<UUID> evidenceIds = run.getEvidence().stream().map(RunEvidence::getEvidenceId).collect(Collectors.toSet());
        Set<UUID> currentRevisionIds = evidenceItems.lockForShare(run.getOwnerId(), evidenceIds).stream()
                .map(Evidence::getCurrentRevision).map(EvidenceRevision::getId).collect(Collectors.toSet());
        return currentRevisionIds.equals(pinnedRevisionIds(run));
    }

    private Set<UUID> pinnedRevisionIds(InferenceRun run) {
        return run.getEvidence().stream().map(RunEvidence::getEvidenceRevisionId).collect(Collectors.toSet());
    }

    private List<CriterionResult> buildResults(InferenceRun run, AssessmentDraft draft, Set<UUID> currentTargets) {
        Map<UUID, RunCriterion> selected = run.getCriteria().stream()
                .collect(Collectors.toMap(RunCriterion::getCriterionVersionId, Function.identity()));
        requireExactly(selected.keySet(), draft.criteria().stream().map(CriterionDraft::criterionVersionId).toList(),
                "criteria differ from the run");
        Map<UUID, CriterionVersion> versions = criterionVersions
                .findVisibleByIds(selected.keySet(), run.getOwnerId()).stream()
                .collect(Collectors.toMap(CriterionVersion::getId, Function.identity()));
        Map<UUID, NormalizedText> texts = evidenceRevisions.findAllById(pinnedRevisionIds(run)).stream()
                .collect(Collectors.toMap(EvidenceRevision::getId, revision -> new NormalizedText(revision.getText())));
        List<PinnedMapping> pinned = pinnedMappings.findPinned(run);
        return draft.criteria().stream().map(criterion -> {
            UUID versionId = criterion.criterionVersionId();
            Set<String> conditionRefs = versions.get(versionId).getConditions().stream()
                    .map(CriterionCondition::getRef).collect(Collectors.toSet());
            requireExactly(conditionRefs, criterion.conditions().stream().map(ConditionDraft::ref).toList(),
                    "conditions differ from the criterion");
            return new CriterionResult(selected.get(versionId),
                    currentTargets.contains(versionId) ? Currentness.CURRENT : Currentness.HISTORICAL,
                    criterion.explanation(), criterion.limitation(), criterion.unresolvedQuestion(),
                    criterion.conditions().stream()
                            .map(condition -> buildCondition(run, versionId, condition, texts, pinned)).toList());
        }).toList();
    }

    private ConditionResult buildCondition(InferenceRun run, UUID versionId, ConditionDraft condition,
            Map<UUID, NormalizedText> texts, List<PinnedMapping> pinned) {
        require(condition.citations().size() >= condition.finding().getMinCitations(), "finding lacks citations");
        List<Citation> citations = condition.citations().stream()
                .map(citation -> buildCitation(run, citation, texts, findLink(versionId, condition.ref(), citation,
                        pinned))).toList();
        return new ConditionResult(condition.ref(), condition.finding(), condition.reason(), citations);
    }

    private Optional<PinnedMapping> findLink(UUID versionId, String conditionRef, CitationDraft citation,
            List<PinnedMapping> pinned) {
        return pinned.stream().filter(link -> !link.rejected() && link.covers(versionId, conditionRef,
                citation.evidenceRevisionId(), citation.start(), citation.end()))
                .max(Comparator.comparing(PinnedMapping::isReviewed));
    }

    private Citation buildCitation(InferenceRun run, CitationDraft citation, Map<UUID, NormalizedText> texts,
            Optional<PinnedMapping> link) {
        NormalizedText text = texts.get(citation.evidenceRevisionId());
        require(text != null, "citation outside the run");
        String excerpt = text.excerpt(citation.start(), citation.end())
                .orElseThrow(() -> new InvalidAnswerException("citation outside the text"));
        return new Citation(run.getId(), citation.evidenceRevisionId(), citation.start(), citation.end(), excerpt,
                link.map(this::statusOf).orElse(MappingStatus.DIRECT),
                link.map(PinnedMapping::decisionId).orElse(null));
    }

    private MappingStatus statusOf(PinnedMapping link) {
        return link.isReviewed() ? MappingStatus.REVIEWED : MappingStatus.PROVISIONAL;
    }

    private <T> void requireExactly(Set<T> expected, List<T> actual, String message) {
        require(actual.size() == expected.size() && new HashSet<>(actual).equals(expected), message);
    }

    private void require(boolean valid, String message) {
        if (!valid) {
            throw new InvalidAnswerException(message);
        }
    }

    private String cursorAt(Assessment assessment) {
        return cursors.encode(new AssessmentPosition(assessment.getGoalId(), assessment.getCreatedAt(),
                assessment.getId()));
    }
}
