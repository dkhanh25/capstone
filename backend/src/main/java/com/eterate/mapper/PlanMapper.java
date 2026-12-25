package com.eterate.mapper;

import com.eterate.common.dto.PlanStepRow;
import com.eterate.common.dto.response.ActionResponse;
import com.eterate.common.dto.response.StepResponse;
import com.eterate.common.entity.ActionRevision;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface PlanMapper {

    @Mapping(target = "step", source = "row")
    @Mapping(target = "stateReason", ignore = true)
    @Mapping(target = "sourcePriority", ignore = true)
    @Mapping(target = "latestResult", ignore = true)
    ActionResponse toActionResponse(PlanStepRow row, String etag);

    StepResponse toStepResponse(PlanStepRow row);

    StepResponse toStepResponse(ActionRevision revision);
}
