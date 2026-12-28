package com.eterate.common.dto;

import com.eterate.common.enums.FeedbackRating;

public record PreviousSuggestion(String task, FeedbackRating rating, String reason) {
}
