package com.eterate.common.dto;

import com.eterate.common.enums.PassageLink;

public record PassageAnswer(String first, String last, PassageLink link, String reason) {
}
