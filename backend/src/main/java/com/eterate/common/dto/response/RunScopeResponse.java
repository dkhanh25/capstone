package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.request.PlanFocus;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RunScopeResponse(UUID goalRevisionId, List<UUID> evidenceRevisionIds, List<UUID> criterionVersionIds,
        List<UUID> mappingDecisionIds, PlanFocus focus, Integer minutes) {
}
