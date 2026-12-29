package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.request.CreatePersonalCriterionRequest;
import com.eterate.common.dto.request.CreatePersonalCriterionVersionRequest;
import com.eterate.common.dto.response.PageResponse;
import com.eterate.common.dto.response.PersonalCriterionResponse;
import com.eterate.common.dto.response.PersonalCriterionVersionResponse;
import com.eterate.common.enums.PersonalCriterionState;

public interface PersonalCriterionService {

    PageResponse<PersonalCriterionResponse> list(UUID ownerId, PersonalCriterionState state, String cursor, int limit);

    PersonalCriterionVersionResponse create(UUID ownerId, String idempotencyKey,
            CreatePersonalCriterionRequest request);

    PageResponse<PersonalCriterionVersionResponse> listVersions(UUID ownerId, UUID criterionId, String cursor,
            int limit);

    PersonalCriterionVersionResponse addVersion(UUID ownerId, UUID criterionId, String idempotencyKey,
            CreatePersonalCriterionVersionRequest request);

    PersonalCriterionResponse archive(UUID ownerId, UUID criterionId);
}
