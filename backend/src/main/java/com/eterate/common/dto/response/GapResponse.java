package com.eterate.common.dto.response;

import java.util.List;

import com.eterate.common.enums.Currentness;
import com.eterate.common.enums.GapKind;

public record GapResponse(GapBasisResponse basis, Currentness currentness, GapKind kind, String expectedCondition,
        String observedSupport, List<GapCitationResponse> citations, String suggestedReason) {
}
