package com.eterate.mapper;

import com.eterate.common.dto.response.GapBasisResponse;
import com.eterate.common.dto.response.GapCitationResponse;
import com.eterate.common.dto.response.GapResponse;
import com.eterate.common.dto.response.PriorityResponse;
import com.eterate.common.dto.response.RankedPriorityResponse;
import com.eterate.common.entity.Citation;
import com.eterate.common.entity.ConditionResult;
import com.eterate.common.entity.CriterionCondition;
import com.eterate.common.entity.PrioritySelection;
import com.eterate.common.enums.GapKind;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = AssessmentMapper.class)
public interface GapMapper {

    @Mapping(target = "basis", source = "result")
    @Mapping(target = "currentness", source = "result.criterionResult.currentness")
    @Mapping(target = "kind", source = "kind")
    @Mapping(target = "expectedCondition", source = "condition.text")
    @Mapping(target = "observedSupport", source = "result.reason")
    @Mapping(target = "citations", source = "result.citations")
    @Mapping(target = "suggestedReason", expression = "java(kind.suggestReason(condition.getTitle()))")
    GapResponse toResponse(ConditionResult result, CriterionCondition condition, GapKind kind);

    @Mapping(target = "assessmentId", source = "criterionResult.assessment.id")
    @Mapping(target = "criterionVersionId", source = "criterionResult.criterionVersionId")
    @Mapping(target = "evidenceRevisionIds", source = "criterionResult.assessment.run.evidence")
    GapBasisResponse toBasis(ConditionResult result);

    @Mapping(target = "start", source = "startOffset")
    @Mapping(target = "end", source = "endOffset")
    GapCitationResponse toCitation(Citation citation);

    @Mapping(target = "basis", source = "gap")
    PriorityResponse toPriority(PrioritySelection priority);

    @Mapping(target = "basis", source = "gap")
    @Mapping(target = "currentness", source = "gap.criterionResult.currentness")
    RankedPriorityResponse toRankedPriority(PrioritySelection priority);
}
