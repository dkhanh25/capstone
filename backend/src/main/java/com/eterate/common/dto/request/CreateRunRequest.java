package com.eterate.common.dto.request;

import java.util.UUID;

import com.eterate.common.enums.TaskKind;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "taskKind",
        visible = true, defaultImpl = ReviewRunRequest.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = ReviewRunRequest.class, names = { "assessment", "mapping" }),
        @JsonSubTypes.Type(value = PlanRunRequest.class, name = "plan") })
public sealed interface CreateRunRequest permits ReviewRunRequest, PlanRunRequest {

    TaskKind taskKind();

    UUID goalRevisionId();
}
