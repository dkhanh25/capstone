package com.eterate.common.dto;

import com.eterate.common.dto.response.ReminderResponse;

public record ReminderSnapshot(String etag, ReminderResponse reminder) {
}
