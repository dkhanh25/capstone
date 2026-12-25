package com.eterate.mapper;

import java.util.List;

import com.eterate.common.dto.response.GoalCriterionResponse;
import com.eterate.common.dto.response.GoalResponse;
import com.eterate.common.dto.response.GoalSummaryResponse;
import com.eterate.common.entity.CriterionVersion;
import com.eterate.common.entity.Goal;
import com.eterate.common.entity.GoalCriterion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface GoalMapper {

    @Mapping(target = "revisionId", source = "goal.currentRevision.id")
    @Mapping(target = "revisionNo", source = "goal.currentRevision.revisionNo")
    @Mapping(target = "title", source = "goal.currentRevision.title")
    @Mapping(target = "skillContext", source = "goal.currentRevision.skillContext")
    @Mapping(target = "minutesPerSession", source = "goal.currentRevision.minutesPerSession")
    @Mapping(target = "criteria", source = "criteria")
    GoalResponse toResponse(Goal goal, List<GoalCriterionResponse> criteria);

    @Mapping(target = "revisionId", source = "currentRevision.id")
    @Mapping(target = "title", source = "currentRevision.title")
    @Mapping(target = "minutesPerSession", source = "currentRevision.minutesPerSession")
    @Mapping(target = "evidenceCount", constant = "0")
    GoalSummaryResponse toSummaryResponse(Goal goal);

    @Mapping(target = "scope", constant = "SHARED")
    @Mapping(target = "title", source = "version.title")
    GoalCriterionResponse toCriterionResponse(GoalCriterion pin, CriterionVersion version);
}
