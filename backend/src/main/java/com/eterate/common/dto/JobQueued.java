package com.eterate.common.dto;

import com.eterate.common.enums.JobKind;

public record JobQueued(JobKind kind) {
}
