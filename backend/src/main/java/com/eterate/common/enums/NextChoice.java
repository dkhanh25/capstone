package com.eterate.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NextChoice {

    KEEP_PLAN("keep_plan", "Tiếp tục theo kế hoạch hiện tại."),
    REVISE_PLAN("revise_plan", "Sửa kế hoạch như bạn đã chọn trong lần tổng kết gần nhất."),
    CLARIFY("clarify", "Làm rõ điều còn vướng trong lần tổng kết gần nhất."),
    PAUSE("pause", "Bạn đã chọn tạm nghỉ trong lần tổng kết gần nhất."),
    REASSESS("reassess", "Đánh giá lại như bạn đã chọn trong lần tổng kết gần nhất.");

    @JsonValue
    @EnumeratedValue
    private final String value;
    private final String defaultReason;
}
