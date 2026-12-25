package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.enums.Finding;
import com.eterate.common.validation.NonBlankText;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.UniqueElements;

public record ConditionDraft(
        @NotNull String ref,
        @NotNull Finding finding,
        @NotNull @NonBlankText String reason,
        @NotNull @UniqueElements List<@NotNull CitationDraft> citations) {
}
