package com.eterate.common.dto;

import java.util.UUID;

public record SuggestionPosition(UUID goalId, UUID versionId) {

    public static SuggestionPosition start(UUID goalId) {
        return new SuggestionPosition(goalId, new UUID(-1, -1));
    }
}
