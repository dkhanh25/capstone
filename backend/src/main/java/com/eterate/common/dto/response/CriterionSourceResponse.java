package com.eterate.common.dto.response;

import java.time.LocalDate;

import com.eterate.common.enums.SourceClaim;

public record CriterionSourceResponse(String title, String url, String version, LocalDate accessedOn, String locator,
        SourceClaim claim, String reuseStatus) {
}
