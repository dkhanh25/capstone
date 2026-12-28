package com.eterate.mapper;

import com.eterate.common.dto.PlanStepRow;
import com.eterate.common.dto.response.ActionResponse;
import com.eterate.common.dto.response.ActionResultResponse;
import com.eterate.common.dto.response.StepResponse;
import com.eterate.common.entity.ActionResult;
import com.eterate.common.entity.ActionRevision;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = GapMapper.class)
public interface PlanMapper {

    @Mapping(target = "step", source = "row")
    ActionResponse toActionResponse(PlanStepRow row, String etag);

    @Mapping(target = "recordedAt", source = "createdAt")
    ActionResultResponse toResultResponse(ActionResult result);

    StepResponse toStepResponse(PlanStepRow row);

    StepResponse toStepResponse(ActionRevision revision);
}
