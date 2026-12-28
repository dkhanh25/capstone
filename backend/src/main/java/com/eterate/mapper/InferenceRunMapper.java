package com.eterate.mapper;

import com.eterate.common.dto.request.CreateRunRequest;
import com.eterate.common.dto.response.RunAcceptedResponse;
import com.eterate.common.dto.response.RunScopeResponse;
import com.eterate.common.entity.InferenceRun;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface InferenceRunMapper {

    @Mapping(target = "acceptedScope", source = "scope")
    RunAcceptedResponse toAcceptedResponse(InferenceRun run, CreateRunRequest scope);

    @Mapping(target = "mappingDecisionIds", source = "mappingDecisionIds.value")
    RunScopeResponse toScopeResponse(CreateRunRequest scope);
}
