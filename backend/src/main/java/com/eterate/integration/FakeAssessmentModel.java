package com.eterate.integration;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.eterate.common.dto.AssessmentAnswer;
import com.eterate.common.dto.AssessmentPrompt;
import com.eterate.common.dto.ConditionAnswer;
import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.SegmentBrief;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.SourceKind;
import org.springframework.stereotype.Component;

@Component
public class FakeAssessmentModel implements AssessmentModel {

    private static final String LABEL = "Kết quả giả lập, chưa được AI phân tích. ";

    @Override
    public String origin() {
        return "fake-adapter";
    }

    @Override
    public AssessmentAnswer assess(AssessmentPrompt prompt, Duration timeout) {
        Optional<String> ownSegment = prompt.evidence().stream()
                .filter(item -> item.sourceKind() != SourceKind.REPORTED_OPINION)
                .flatMap(item -> item.segments().stream()).map(SegmentBrief::ref).findFirst();
        List<ConditionAnswer> conditions = new ArrayList<>();
        for (ConditionBrief condition : prompt.criterion().conditions()) {
            conditions.add(conditions.isEmpty() && ownSegment.isPresent()
                    ? new ConditionAnswer(condition.ref(), Finding.SUPPORTED, List.of(ownSegment.get()),
                            LABEL + "Đoạn đầu tiên của minh chứng được chọn làm ví dụ trích dẫn.")
                    : new ConditionAnswer(condition.ref(), Finding.MISSING, List.of(),
                            LABEL + "Điều kiện này được để trống làm ví dụ."));
        }
        return new AssessmentAnswer(conditions, LABEL + "Nội dung chỉ dùng để kiểm tra luồng xử lý.",
                LABEL + "Không dùng kết quả này để nhận định kỹ năng.", null);
    }
}
