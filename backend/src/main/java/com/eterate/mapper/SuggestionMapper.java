package com.eterate.mapper;

import java.util.List;
import java.util.UUID;

import com.eterate.common.dto.response.FeedbackResponse;
import com.eterate.common.dto.response.SuggestionResponse;
import com.eterate.common.dto.response.SuggestionSourceResponse;
import com.eterate.common.entity.CriterionSource;
import com.eterate.common.entity.Suggestion;
import com.eterate.common.entity.SuggestionFeedback;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(uses = GapMapper.class)
public interface SuggestionMapper {

    @Mapping(target = "versionId", source = "suggestion.latestVersion.id")
    @Mapping(target = "versionNo", source = "suggestion.latestVersion.versionNo")
    @Mapping(target = "runId", source = "suggestion.latestVersion.runId")
    @Mapping(target = "basis", source = "suggestion.gap")
    @Mapping(target = "kind", source = "suggestion.latestVersion.kind")
    @Mapping(target = "step", source = "suggestion.latestVersion")
    @Mapping(target = "reason", source = "suggestion.latestVersion.reason")
    @Mapping(target = "sources", source = "sources")
    @Mapping(target = "latestFeedback", source = "suggestion.latestVersion.latestFeedback")
    @Mapping(target = "createdAt", source = "suggestion.latestVersion.createdAt")
    SuggestionResponse toResponse(Suggestion suggestion, List<CriterionSource> sources, UUID savedActionId);

    SuggestionSourceResponse toSourceResponse(CriterionSource source);

    FeedbackResponse toFeedbackResponse(SuggestionFeedback feedback);
}
