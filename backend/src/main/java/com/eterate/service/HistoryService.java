package com.eterate.service;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.dto.response.HistoryEventResponse;
import com.eterate.common.dto.response.PageResponse;

public interface HistoryService {

    PageResponse<HistoryEventResponse> list(UUID ownerId, UUID goalId, String cursor, int limit);

    Optional<UUID> findNewestEvent(UUID ownerId, UUID goalId);
}
