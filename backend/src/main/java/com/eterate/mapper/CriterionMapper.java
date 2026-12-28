package com.eterate.mapper;

import com.eterate.common.dto.response.CatalogReviewResponse;
import com.eterate.common.dto.response.CatalogVersionResponse;
import com.eterate.common.dto.response.CriterionContentResponse;
import com.eterate.common.dto.response.PublishedCriterionResponse;
import com.eterate.common.entity.CriterionReview;
import com.eterate.common.entity.CriterionVersion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface CriterionMapper {

    @Mapping(target = "criterionId", source = "criterion.id")
    @Mapping(target = "criterionVersionId", source = "id")
    @Mapping(target = "code", source = "criterion.code")
    @Mapping(target = "content", source = ".")
    PublishedCriterionResponse toPublishedResponse(CriterionVersion version);

    @Mapping(target = "criterionId", source = "criterion.id")
    @Mapping(target = "criterionVersionId", source = "id")
    @Mapping(target = "code", source = "criterion.code")
    @Mapping(target = "content", source = ".")
    CatalogVersionResponse toCatalogResponse(CriterionVersion version);

    @Mapping(target = "reviewedAt", source = "createdAt")
    CatalogReviewResponse toReviewResponse(CriterionReview review);

    CriterionContentResponse toContentResponse(CriterionVersion version);
}
