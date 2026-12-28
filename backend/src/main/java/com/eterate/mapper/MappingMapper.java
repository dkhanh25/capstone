package com.eterate.mapper;

import com.eterate.common.dto.response.AssociationResponse;
import com.eterate.common.dto.response.MappingDecisionResponse;
import com.eterate.common.dto.response.MappingProposalResponse;
import com.eterate.common.entity.Association;
import com.eterate.common.entity.MappingDecision;
import com.eterate.common.entity.MappingProposal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface MappingMapper {

    @Mapping(target = "proposalId", source = "id")
    MappingProposalResponse toProposalResponse(MappingProposal proposal);

    @Mapping(target = "decisionId", source = "id")
    MappingDecisionResponse toDecisionResponse(MappingDecision decision);

    @Mapping(target = "start", source = "startOffset")
    @Mapping(target = "end", source = "endOffset")
    AssociationResponse toAssociationResponse(Association association);
}
