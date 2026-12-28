package com.eterate.integration;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.eterate.common.dto.ConditionBrief;
import com.eterate.common.dto.CriterionPrompt;
import com.eterate.common.dto.ModelPrompt;
import com.eterate.common.dto.PlanPrompt;
import com.eterate.common.dto.SegmentBrief;
import com.eterate.common.enums.Finding;
import com.eterate.common.enums.PassageLink;
import com.eterate.common.enums.SourceKind;
import com.eterate.common.enums.SuggestionKind;
import com.eterate.common.enums.TaskKind;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

public class FakeModel implements LanguageModel {

    private static final String LABEL = "Kết quả giả lập, chưa được AI phân tích. ";
    private static final String CITED = LABEL + "Đoạn đầu tiên của minh chứng được chọn làm ví dụ trích dẫn.";

    private final JsonMapper json = new JsonMapper();

    @Override
    public String origin() {
        return "fake-adapter";
    }

    @Override
    public <P extends ModelPrompt, A> A ask(ModelProtocol<P, A> protocol, P prompt, Duration timeout) {
        ObjectNode answer = switch (prompt) {
            case CriterionPrompt criterion -> review(criterion, protocol.taskKind());
            case PlanPrompt plan -> suggest();
        };
        return protocol.read(json.writeValueAsString(answer));
    }

    private ObjectNode review(CriterionPrompt prompt, TaskKind taskKind) {
        Optional<String> ownSegment = prompt.evidence().stream()
                .filter(item -> item.sourceKind() != SourceKind.REPORTED_OPINION)
                .flatMap(item -> item.segments().stream()).map(SegmentBrief::ref).findFirst();
        List<String> refs = prompt.criterion().conditions().stream().map(ConditionBrief::ref).toList();
        return taskKind == TaskKind.MAPPING ? map(refs, ownSegment) : assess(refs, ownSegment);
    }

    private ObjectNode suggest() {
        ObjectNode answer = json.createObjectNode().put("check", LABEL).put("kind", SuggestionKind.CLARIFY.getValue())
                .put("task", LABEL + "Đọc lại phần bạn đã viết và ghi thêm một câu.")
                .put("expectedOutput", LABEL + "Một câu bổ sung.")
                .put("completionCondition", LABEL + "Câu bổ sung đã có trong minh chứng.")
                .put("estimatedMinutes", 1)
                .put("reason", LABEL + "Nội dung chỉ dùng để kiểm tra luồng xử lý.");
        answer.putArray("sourceRefs");
        return answer;
    }

    private ObjectNode assess(List<String> refs, Optional<String> segment) {
        ObjectNode answer = json.createObjectNode();
        for (String ref : refs) {
            boolean example = ref.equals(refs.getFirst()) && segment.isPresent();
            answer.withArray("conditions").addPOJO(Map.of(
                    "ref", ref,
                    "segmentRefs", example ? List.of(segment.get()) : List.of(),
                    "check", LABEL,
                    "finding", example ? Finding.SUPPORTED : Finding.MISSING,
                    "reason", example ? CITED : LABEL + "Điều kiện này được để trống làm ví dụ."));
        }
        return answer.put("explanation", LABEL + "Nội dung chỉ dùng để kiểm tra luồng xử lý.")
                .put("limitation", LABEL + "Không dùng kết quả này để nhận định kỹ năng.")
                .putNull("unresolvedQuestion");
    }

    private ObjectNode map(List<String> refs, Optional<String> segment) {
        ObjectNode answer = json.createObjectNode();
        for (String ref : refs) {
            boolean example = ref.equals(refs.getFirst()) && segment.isPresent();
            answer.withArray("conditions").addPOJO(Map.of("ref", ref, "passages", example
                    ? List.of(Map.of("first", segment.get(), "last", segment.get(), "check", LABEL,
                            "link", PassageLink.DIRECT, "reason", CITED))
                    : List.of()));
        }
        return answer.put("noMatchReason", segment.isPresent() ? null
                : LABEL + "Minh chứng không có đoạn nào do người học viết.");
    }
}
