package com.eterate.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.eterate.common.dto.HistoryPosition;
import com.eterate.common.dto.response.HistoryEventResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.entity.Assessment;
import com.eterate.common.entity.CriterionResult;
import com.eterate.common.entity.GoalRevision;
import com.eterate.common.entity.HistoryEvent;
import com.eterate.common.enums.Comparison;
import com.eterate.common.enums.HistoryKind;
import com.eterate.exception.BadRequestException;
import com.eterate.exception.NotFoundException;
import com.eterate.mapper.HistoryMapper;
import com.eterate.repository.AssessmentRepository;
import com.eterate.repository.GoalRepository;
import com.eterate.repository.GoalRevisionRepository;
import com.eterate.repository.HistoryEventRepository;
import com.eterate.service.HistoryService;
import com.eterate.util.CursorCodec;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HistoryServiceImpl implements HistoryService {

    private final HistoryEventRepository events;
    private final GoalRepository goals;
    private final GoalRevisionRepository goalRevisions;
    private final AssessmentRepository assessments;
    private final HistoryMapper mapper;
    private final CursorCodec cursors;

    @Override
    public PageResponse<HistoryEventResponse> list(UUID ownerId, UUID goalId, String cursor, int limit) {
        HistoryPosition before = cursor == null
                ? HistoryPosition.start(goalId)
                : cursors.decode(cursor, HistoryPosition.class);
        if (!goals.existsByIdAndOwnerId(goalId, ownerId)) {
            throw new NotFoundException();
        }
        if (!before.goalId().equals(goalId)) {
            throw new BadRequestException();
        }
        List<HistoryEvent> rows = events.findPageBefore(ownerId, goalId, before.occurredAt(), before.eventId(),
                Limit.of(limit + 1));
        Map<UUID, Comparison> comparisons = compareAssessments(rows);
        return PageResponse.of(rows, limit,
                event -> mapper.toResponse(event,
                        comparisons.getOrDefault(event.getEventId(), Comparison.NOT_APPLICABLE)),
                event -> cursors.encode(new HistoryPosition(goalId, event.getOccurredAt(), event.getEventId())));
    }

    @Override
    public Optional<UUID> findNewestEvent(UUID ownerId, UUID goalId) {
        HistoryPosition start = HistoryPosition.start(goalId);
        return events.findPageBefore(ownerId, goalId, start.occurredAt(), start.eventId(), Limit.of(1)).stream()
                .findFirst().map(HistoryEvent::getEventId);
    }

    private Map<UUID, Comparison> compareAssessments(List<HistoryEvent> rows) {
        List<HistoryEvent> listed = rows.stream().filter(row -> row.getKind() == HistoryKind.ASSESSMENT).toList();
        if (listed.isEmpty()) {
            return Map.of();
        }
        HistoryEvent newest = listed.getFirst();
        List<Assessment> sequence = new ArrayList<>(List.of(assessments.findById(newest.getEventId()).orElseThrow()));
        sequence.addAll(assessments.findPageAfter(newest.getOwnerId(), newest.getGoalId(), newest.getOccurredAt(),
                newest.getEventId(), Limit.of(listed.size())));
        Map<UUID, GoalRevision> goalsByRevision = goalRevisions.findAllById(sequence.stream()
                .map(assessment -> assessment.getRun().getGoalRevisionId()).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(GoalRevision::getId, Function.identity()));
        Map<UUID, Comparison> comparisons = new HashMap<>();
        for (int i = 0; i + 1 < sequence.size(); i++) {
            comparisons.put(sequence.get(i).getId(), compare(sequence.get(i + 1), sequence.get(i), goalsByRevision));
        }
        return comparisons;
    }

    private Comparison compare(Assessment previous, Assessment current, Map<UUID, GoalRevision> goalsByRevision) {
        Map<UUID, UUID> before = versionsByCriterion(previous);
        Map<UUID, UUID> after = versionsByCriterion(current);
        if (after.entrySet().stream().anyMatch(entry -> before.containsKey(entry.getKey())
                && !before.get(entry.getKey()).equals(entry.getValue()))) {
            return Comparison.CRITERION_CHANGED;
        }
        if (!previous.getRun().getMethodVersion().equals(current.getRun().getMethodVersion())
                || !previous.getModelOrigin().equals(current.getModelOrigin())) {
            return Comparison.METHOD_CHANGED;
        }
        boolean sameScope = before.keySet().equals(after.keySet())
                && goalsByRevision.get(previous.getRun().getGoalRevisionId())
                        .hasSameSkillContext(goalsByRevision.get(current.getRun().getGoalRevisionId()));
        return sameScope ? Comparison.COMPARABLE : Comparison.SCOPE_CHANGED;
    }

    private Map<UUID, UUID> versionsByCriterion(Assessment assessment) {
        return assessment.getCriteria().stream()
                .collect(Collectors.toMap(CriterionResult::getCriterionId, CriterionResult::getCriterionVersionId));
    }
}
