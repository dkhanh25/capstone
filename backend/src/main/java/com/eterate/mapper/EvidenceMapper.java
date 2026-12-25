package com.eterate.mapper;

import com.eterate.common.dto.EvidenceRow;
import com.eterate.common.dto.response.EvidenceResponse;
import com.eterate.common.dto.response.EvidenceRevisionResponse;
import com.eterate.common.dto.response.EvidenceSummaryResponse;
import com.eterate.common.entity.Evidence;
import com.eterate.common.entity.EvidenceRevision;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface EvidenceMapper {

    @Mapping(target = "current", source = "evidence.currentRevision")
    EvidenceResponse toResponse(Evidence evidence, String etag);

    @Mapping(target = "revisionId", source = "id")
    EvidenceRevisionResponse toRevisionResponse(EvidenceRevision revision);

    @Mapping(target = "inUse", constant = "false")
    EvidenceSummaryResponse toSummaryResponse(EvidenceRow row, String etag);
}
