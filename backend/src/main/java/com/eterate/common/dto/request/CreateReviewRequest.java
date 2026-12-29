package com.eterate.common.dto.request;

import java.util.List;
import java.util.UUID;

import com.eterate.common.enums.NextChoice;
import com.eterate.common.enums.ReviewObservation;
import com.eterate.common.validation.NonBlankText;
import com.eterate.util.Texts;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.UniqueElements;

public record CreateReviewRequest(
        @JsonProperty(required = true) UUID expectedPlanRevisionId,
        @JsonProperty(required = true) UUID actionId,
        @NotNull @UniqueElements List<@NotNull UUID> resultIds,
        @NotNull ReviewObservation observation,
        @JsonProperty(required = true) @NonBlankText String reflection,
        @JsonProperty(required = true) @NonBlankText String obstacles,
        @JsonProperty(required = true) UUID evidenceRevisionId,
        @NotNull NextChoice nextChoice,
        @JsonProperty(required = true) @NonBlankText String nextReason) {

    public CreateReviewRequest normalized() {
        return new CreateReviewRequest(expectedPlanRevisionId, actionId, resultIds.stream().sorted().toList(),
                observation, Texts.strip(reflection), Texts.strip(obstacles), evidenceRevisionId, nextChoice,
                Texts.strip(nextReason));
    }
}
