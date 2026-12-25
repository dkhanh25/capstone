package com.eterate.common.dto;

public record CriterionPosition(String code, int versionNo) {

    public static final CriterionPosition START = new CriterionPosition("", 0);
}
