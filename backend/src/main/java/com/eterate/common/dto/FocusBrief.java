package com.eterate.common.dto;

import com.eterate.common.enums.Finding;

public record FocusBrief(String condition, Finding gap, String review) {
}
