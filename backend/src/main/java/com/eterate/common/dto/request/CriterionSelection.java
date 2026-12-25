package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.enums.CriterionRole;
import jakarta.validation.constraints.NotNull;

public record CriterionSelection(@NotNull UUID criterionVersionId, @NotNull CriterionRole role) {
}
