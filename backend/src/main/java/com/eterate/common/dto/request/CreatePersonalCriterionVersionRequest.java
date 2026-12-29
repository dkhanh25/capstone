package com.eterate.common.dto.request;

import java.util.List;
import java.util.UUID;

import com.eterate.common.constants.PersonalLimits;
import com.eterate.common.dto.PersonalContent;
import com.eterate.common.validation.NonBlankText;
import com.eterate.util.Texts;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.CodePointLength;

public record CreatePersonalCriterionVersionRequest(
        @NotNull UUID expectedVersionId,
        @NotNull @NonBlankText @CodePointLength(max = PersonalLimits.TITLE) String title,
        @NotNull @Size(min = 1, max = PersonalLimits.ITEMS)
        List<@NotNull @NonBlankText @CodePointLength(max = PersonalLimits.CONDITION) String> conditions,
        @NotNull @Size(max = PersonalLimits.ITEMS)
        List<@NotNull @NonBlankText @CodePointLength(max = PersonalLimits.SOURCE) String> sources) {

    public PersonalContent content() {
        return new PersonalContent(Texts.strip(title), conditions.stream().map(Texts::strip).toList(),
                sources.stream().map(Texts::strip).toList());
    }
}
