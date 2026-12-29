package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum HistoryKind {

    ACTION_RESULT("action_result"),
    ACTION_TRANSITION("action_transition"),
    EVIDENCE("evidence"),
    FEEDBACK("feedback"),
    REVIEW("review"),
    PLAN_REVISION("plan_revision"),
    ASSESSMENT("assessment"),
    GOAL_CHANGE("goal_change"),
    DISPUTE("dispute");

    @JsonValue
    @EnumeratedValue
    private final String value;
}
