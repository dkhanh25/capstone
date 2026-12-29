package com.eterate.mapper;

import com.eterate.common.dto.response.PersonalConditionResponse;
import com.eterate.common.dto.response.PersonalCriterionResponse;
import com.eterate.common.dto.response.PersonalCriterionVersionResponse;
import com.eterate.common.entity.CriterionCondition;
import com.eterate.common.entity.CriterionVersion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface PersonalCriterionMapper {

    @Mapping(target = "id", source = "criterion.id")
    @Mapping(target = "state", source = "criterion.state")
    @Mapping(target = "archivedAt", source = "criterion.archivedAt")
    @Mapping(target = "latestVersion", source = ".")
    PersonalCriterionResponse toResponse(CriterionVersion latestVersion);

    @Mapping(target = "id", source = "criterion.id")
    @Mapping(target = "versionId", source = "id")
    @Mapping(target = "scope", source = "criterion.scope")
    @Mapping(target = "sources", source = "declaredSources")
    PersonalCriterionVersionResponse toVersionResponse(CriterionVersion version);

    PersonalConditionResponse toConditionResponse(CriterionCondition condition);
}
