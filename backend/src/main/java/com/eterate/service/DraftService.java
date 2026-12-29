package com.eterate.service;

import java.util.Optional;
import java.util.UUID;

import com.eterate.common.dto.request.SaveDraftRequest;
import com.eterate.common.dto.response.DraftResponse;
import com.eterate.common.dto.response.PageResponse;

public interface DraftService {

    PageResponse<DraftResponse> list(UUID ownerId, UUID goalId, String cursor, int limit);

    DraftResponse save(UUID ownerId, UUID goalId, SaveDraftRequest request);

    void discard(UUID ownerId, UUID draftId);

    Optional<DraftResponse> findLatest(UUID ownerId, UUID goalId);

    void reviewSaved(UUID goalId);

    void resultSaved(UUID actionId);
}
