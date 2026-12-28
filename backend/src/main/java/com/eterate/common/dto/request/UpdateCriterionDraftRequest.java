package com.eterate.common.dto.request;

import com.eterate.common.dto.CriterionContent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record UpdateCriterionDraftRequest(@NotNull @Valid CriterionContent content) {
}
