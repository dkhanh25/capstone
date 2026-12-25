package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GapKind {

    MISSING_EVIDENCE("missing_evidence", "Cần bổ sung minh chứng cho điều kiện “%s”."),
    CONFLICTING_EVIDENCE("conflicting_evidence", "Cần làm rõ phần mâu thuẫn trong minh chứng của điều kiện “%s”."),
    OBSERVED_UNMET("observed_unmet", "Cần xem lại nội dung đã nộp cho điều kiện “%s”.");

    @JsonValue
    private final String value;
    private final String reasonTemplate;

    public static GapKind of(Finding finding) {
        return switch (finding) {
            case MISSING -> MISSING_EVIDENCE;
            case CONFLICTING -> CONFLICTING_EVIDENCE;
            case UNMET -> OBSERVED_UNMET;
            case SUPPORTED -> throw new IllegalArgumentException("A supported condition has no gap");
        };
    }

    public String suggestReason(String conditionTitle) {
        return reasonTemplate.formatted(conditionTitle);
    }
}
