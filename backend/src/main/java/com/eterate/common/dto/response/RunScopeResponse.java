package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

public record RunScopeResponse(UUID goalRevisionId, List<UUID> evidenceRevisionIds, List<UUID> criterionVersionIds,
        @JsonInclude(JsonInclude.Include.NON_NULL) List<UUID> mappingDecisionIds) {
}
