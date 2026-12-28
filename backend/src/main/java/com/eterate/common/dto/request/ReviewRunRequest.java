package com.eterate.common.dto.request;

import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.Change;
import com.eterate.common.enums.TaskKind;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.UniqueElements;

public record ReviewRunRequest(
        @NotNull TaskKind taskKind,
        @NotNull UUID goalRevisionId,
        @NotEmpty @UniqueElements List<@NotNull UUID> evidenceRevisionIds,
        @NotEmpty @UniqueElements List<@NotNull UUID> criterionVersionIds,
        Change<@NotNull @UniqueElements List<@NotNull UUID>> mappingDecisionIds) implements CreateRunRequest {
}
