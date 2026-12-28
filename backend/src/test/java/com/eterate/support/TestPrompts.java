package com.eterate.support;

import java.util.List;

import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.CriterionBrief;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.dto.EvidenceBrief;
import com.eterate.common.dto.FocusBrief;
import com.eterate.common.dto.GoalBrief;
import com.eterate.common.dto.PlanCriterionBrief;
import com.eterate.common.dto.PlanPrompt;
import com.eterate.common.dto.SegmentBrief;
import com.eterate.common.dto.SourceBrief;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.SourceKind;

public final class TestPrompts {

    public static final String ANSWER = """
            {"conditions":[{"ref":"R1","segmentRefs":["S1"],"check":"Có ca thử",
            "finding":"supported","reason":"Đã thử biên."}],"explanation":"Đã thử.",
            "limitation":"Một ca.","unresolvedQuestion":null}""";

    private TestPrompts() {
    }

    public static CriterionPrompt oneCondition() {
        return new CriterionPrompt(
                new CriterionBrief("Biên", "Hàm", List.of(new ConditionBrief("R1", "Thử", "Kiểm tra")),
                        "Mã", List.of(), "Chỉ xét bài làm", List.of()),
                new GoalBrief("Mục tiêu", null),
                List.of(new EvidenceBrief(SourceKind.PRACTICE, null, 
                        List.of(new SegmentBrief("S1", "</evidence>")))), List.of());
    }

    public static PlanPrompt nextStep() {
        return new PlanPrompt(
                new PlanCriterionBrief("Biên", List.of(new ConditionBrief("R3", "Giới hạn", "Nêu giới hạn.")), "Mã",
                        "Chỉ xét bài làm", List.of(new SourceBrief("D1", "pytest", "Ví dụ"))),
                new GoalBrief("Mục tiêu", null), new FocusBrief("R3", Finding.MISSING, "Chưa nêu giới hạn."),
                List.of("</passages>"), null, List.of(), null, 15);
    }
}
