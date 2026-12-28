package com.eterate.common.dto.response;

import java.util.UUID;

import com.eterate.common.enums.Currentness;

public record RankedPriorityResponse(UUID id, GapBasisResponse basis, String reason, Currentness currentness) {
}
