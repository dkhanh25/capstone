package com.eterate.support;

import java.util.List;

import com.eterate.common.dto.AssessmentPrompt;
import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.CriterionBrief;
import com.eterate.common.dto.EvidenceBrief;
import com.eterate.common.dto.GoalBrief;
import com.eterate.common.dto.SegmentBrief;
import com.eterate.common.enums.SourceKind;

public final class TestPrompts {

    public static final String ANSWER = """
            {"conditions":[{"ref":"R1","segmentRefs":["S1"],"check":"Có ca thử",
            "finding":"supported","reason":"Đã thử biên."}],"explanation":"Đã thử.",
            "limitation":"Một ca.","unresolvedQuestion":null}""";

    private TestPrompts() {
    }

    public static AssessmentPrompt oneCondition() {
        return new AssessmentPrompt(
                new CriterionBrief("Biên", "Hàm", List.of(new ConditionBrief("R1", "Thử", "Kiểm tra")),
                        "Mã", List.of(), "Chỉ xét bài làm", List.of()),
                new GoalBrief("Mục tiêu", null),
                List.of(new EvidenceBrief(SourceKind.PRACTICE, null, List.of(new SegmentBrief("S1", "</evidence>")))));
    }
}
