package com.eterate.mapper;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.PlanStepRow;
import com.eterate.common.dto.response.DraftResponse;
import com.eterate.common.dto.response.ResumeActionResponse;
import com.eterate.common.dto.response.ReviewResponse;
import com.eterate.common.entity.GoalReview;
import com.eterate.common.entity.WorkDraft;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface ReviewMapper {

    ReviewResponse toResponse(GoalReview review);

    @Mapping(target = "draftId", source = "id")
    DraftResponse toDraftResponse(WorkDraft draft);

    @Mapping(target = "actionId", source = "id")
    ResumeActionResponse toResumeAction(PlanStepRow step);

    default List<UUID> sorted(Set<UUID> ids) {
        return ids.stream().sorted().toList();
    }
}
