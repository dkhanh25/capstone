package com.eterate.mapper;

import com.eterate.common.dto.request.PlanRunRequest;
import com.eterate.common.dto.request.ReviewRunRequest;
import com.eterate.common.dto.response.RunAcceptedResponse;
import com.eterate.common.dto.response.RunScopeResponse;
import com.eterate.common.entity.InferenceRun;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface InferenceRunMapper {

    RunAcceptedResponse toAcceptedResponse(InferenceRun run, RunScopeResponse acceptedScope);

    @Mapping(target = "mappingDecisionIds", source = "mappingDecisionIds.value")
    @Mapping(target = "focus", ignore = true)
    @Mapping(target = "minutes", ignore = true)
    RunScopeResponse toScopeResponse(ReviewRunRequest scope);

    @Mapping(target = "evidenceRevisionIds", ignore = true)
    @Mapping(target = "criterionVersionIds", ignore = true)
    @Mapping(target = "mappingDecisionIds", ignore = true)
    RunScopeResponse toScopeResponse(PlanRunRequest scope, int minutes);
}
