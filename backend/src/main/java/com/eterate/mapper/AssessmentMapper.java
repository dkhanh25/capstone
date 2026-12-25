package com.eterate.mapper;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.eterate.common.dto.response.AssessmentRefResponse;
import com.eterate.common.dto.response.AssessmentResponse;
import com.eterate.common.dto.response.CitationResponse;
import com.eterate.common.entity.Assessment;
import com.eterate.common.entity.Citation;
import com.eterate.common.entity.RunEvidence;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface AssessmentMapper {

    @Mapping(target = "assessmentId", source = "id")
    @Mapping(target = "runId", source = "run.id")
    @Mapping(target = "goalRevisionId", source = "run.goalRevisionId")
    @Mapping(target = "methodVersion", source = "run.methodVersion")
    @Mapping(target = "evidenceRevisionIds", source = "run.evidence")
    @Mapping(target = "mappingDecisionIds", expression = "java(java.util.List.of())")
    AssessmentResponse toResponse(Assessment assessment);

    @Mapping(target = "assessmentId", source = "id")
    AssessmentRefResponse toRefResponse(Assessment assessment);

    @Mapping(target = "start", source = "startOffset")
    @Mapping(target = "end", source = "endOffset")
    @Mapping(target = "mappingStatus", constant = "direct")
    @Mapping(target = "mappingDecisionId", ignore = true)
    CitationResponse toCitationResponse(Citation citation);

    default List<UUID> toRevisionIds(Set<RunEvidence> evidence) {
        return evidence.stream().map(RunEvidence::getEvidenceRevisionId).sorted().toList();
    }
}
