package com.eterate.common.dto.response;

import java.util.UUID;

public record PriorityResponse(UUID id, GapBasisResponse basis, String reason) {
}
