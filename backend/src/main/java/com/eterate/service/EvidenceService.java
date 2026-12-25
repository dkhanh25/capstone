package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.request.CreateEvidenceRequest;
import com.eterate.common.dto.request.UpdateEvidenceRequest;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.dto.response.EvidenceRevisionListResponse;
import com.eterate.common.dto.response.EvidenceSummaryResponse;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.enums.SourceKind;

public interface EvidenceService {

    PageResponse<EvidenceSummaryResponse> list(UUID ownerId, UUID goalId, SourceKind sourceKind, Boolean inUse,
            String cursor, int limit);

    EvidenceResponse create(UUID ownerId, UUID goalId, String idempotencyKey, CreateEvidenceRequest request);

    EvidenceResponse update(UUID ownerId, UUID evidenceId, String ifMatch, UpdateEvidenceRequest request);

    EvidenceRevisionListResponse listRevisions(UUID ownerId, UUID evidenceId, String cursor, int limit);
}
