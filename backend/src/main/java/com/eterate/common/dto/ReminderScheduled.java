package com.eterate.common.dto;

import java.time.Instant;

public record ReminderScheduled(Instant dueAt) {
}
