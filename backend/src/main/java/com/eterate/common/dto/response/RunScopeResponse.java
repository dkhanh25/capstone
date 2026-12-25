package com.eterate.common.dto.response;

import java.util.List;
import java.util.UUID;

public record RunScopeResponse(UUID goalRevisionId, List<UUID> evidenceRevisionIds, List<UUID> criterionVersionIds,
        List<UUID> mappingDecisionIds) {
}
