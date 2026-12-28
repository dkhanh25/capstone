package com.eterate.service;

import java.util.UUID;

import com.eterate.common.dto.CatalogVersionSnapshot;
import com.eterate.common.dto.CriterionContent;
import com.eterate.common.dto.request.CreateCriterionRequest;
import com.eterate.common.dto.request.CreateCriterionVersionRequest;
import com.eterate.common.dto.request.ReviewCriterionRequest;

public interface CatalogAuthoringService {

    CatalogVersionSnapshot create(UUID operatorId, String idempotencyKey, CreateCriterionRequest request);

    CatalogVersionSnapshot addVersion(UUID operatorId, UUID criterionId, String idempotencyKey,
            CreateCriterionVersionRequest request);

    CatalogVersionSnapshot update(UUID versionId, String ifMatch, CriterionContent content);

    CatalogVersionSnapshot review(UUID operatorId, UUID versionId, String ifMatch, String idempotencyKey,
            ReviewCriterionRequest request);

    CatalogVersionSnapshot publish(UUID versionId, String ifMatch, String reviewId);

    CatalogVersionSnapshot retire(UUID versionId, String ifMatch);
}
