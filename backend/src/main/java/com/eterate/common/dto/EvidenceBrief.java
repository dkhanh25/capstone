package com.eterate.common.dto;

import java.util.List;

import com.eterate.common.enums.SourceKind;

public record EvidenceBrief(SourceKind sourceKind, String contribution, List<SegmentBrief> segments) {
}
