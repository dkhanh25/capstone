package com.eterate.mapper;

import java.util.Map;

import com.eterate.common.dto.response.HistoryEventResponse;
import com.eterate.common.entity.HistoryEvent;
import com.eterate.common.enums.Comparison;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface HistoryMapper {

    Map<String, String> GOAL_EVENTS = Map.of(
            "pause", "Tạm dừng mục tiêu",
            "resume", "Tiếp tục mục tiêu",
            "close", "Đóng mục tiêu",
            "reopen", "Mở lại mục tiêu");
    Map<String, String> ACTION_EVENTS = Map.of(
            "start", "Bắt đầu bước",
            "block", "Bước gặp trở ngại",
            "continue", "Làm tiếp bước",
            "pause", "Tạm dừng bước",
            "resume", "Quay lại bước",
            "complete", "Hoàn thành bước",
            "skip", "Bỏ qua bước",
            "reopen", "Mở lại bước");
    Map<String, String> RATINGS = Map.of(
            "useful", "Đánh giá gợi ý là hữu ích",
            "not_useful", "Đánh giá gợi ý là chưa hữu ích",
            "withdrawn", "Rút lại đánh giá gợi ý");
    Map<String, String> OBSERVATIONS = Map.of(
            "not_started", "chưa bắt đầu",
            "in_progress", "đang làm",
            "blocked", "gặp trở ngại",
            "paused", "tạm dừng",
            "skipped", "bỏ qua",
            "completed", "đã hoàn thành");

    @Mapping(target = "summary", source = "event")
    HistoryEventResponse toResponse(HistoryEvent event, Comparison comparison);

    default String summarize(HistoryEvent event) {
        return switch (event.getKind()) {
            case GOAL_CHANGE -> event.getDetail() == null
                    ? revised("mục tiêu", "Tạo", event)
                    : GOAL_EVENTS.get(event.getDetail());
            case EVIDENCE -> revised("minh chứng", "Thêm", event);
            case ACTION_RESULT -> "Ghi kết quả bước: " + event.getLabel();
            case ACTION_TRANSITION -> ACTION_EVENTS.get(event.getDetail()) + ": " + event.getLabel();
            case FEEDBACK -> RATINGS.get(event.getDetail());
            case REVIEW -> "Tổng kết: " + OBSERVATIONS.get(event.getDetail());
            case PLAN_REVISION -> (event.getRevisionNo() == 1 ? "Lập kế hoạch" : "Sửa kế hoạch")
                    + ", bản " + event.getRevisionNo();
            case ASSESSMENT -> "Đánh giá theo tiêu chí";
            case DISPUTE -> "Phản hồi kết quả đánh giá";
        };
    }

    private static String revised(String object, String firstVerb, HistoryEvent event) {
        return event.getRevisionNo() == 1
                ? firstVerb + " " + object + ": " + event.getLabel()
                : "Sửa " + object + ", bản " + event.getRevisionNo() + ": " + event.getLabel();
    }
}
