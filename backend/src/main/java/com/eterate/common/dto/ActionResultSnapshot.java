package com.eterate.common.dto;

import com.eterate.common.dto.response.ActionResultResponse;

public record ActionResultSnapshot(String etag, ActionResultResponse result) {
}
